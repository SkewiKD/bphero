package backpackhero.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.util.Objects;

import com.github.forax.zen.ApplicationContext;

import backpackhero.model.Backpack;
import backpackhero.model.Position;
import backpackhero.model.item.Equipment;
import backpackhero.model.item.Item;

/**
 * BackpackView s'occupe :
 * - de la conversion indices (ligne/colonne) <-> coordonnées réelles,
 * - de l'affichage de la grille du backpack,
 * - de l'affichage des équipements.
 */
public record BackpackView(int xOrigin, int yOrigin, int height, int width, int squareSize) {

  private static final Color ACTIVE_FILL     = new Color(64, 80, 64);
  private static final Color ACTIVE_BORDER   = new Color(140, 200, 140);
  private static final Color INACTIVE_FILL   = new Color(40, 40, 40);
  private static final Color INACTIVE_BORDER = new Color(90, 90, 90);

  /**
   * Constructeur canonique avec quelques vérifications.
   */
  public BackpackView {
    if (squareSize <= 0) {
      throw new IllegalArgumentException("squareSize must be > 0");
    }
    if (height <= 0 || width <= 0) {
      throw new IllegalArgumentException("invalid grid dimensions");
    }
  }

  /**
   * Initialise une vue du backpack à partir d'une origine (xOrigin, yOrigin)
   * et d'une longueur (carré de côté length) qui servira de hauteur.
   * 
   * Même idée que SimpleGameView.initGameGraphics :
   * - height = length,
   * - width = nbColonnes * squareSize.
   * 
   * @param xOrigin abscisse du coin haut-gauche de la zone d'affichage
   * @param yOrigin ordonnée du coin haut-gauche de la zone d'affichage
   * @param length  hauteur totale de la zone d'affichage
   * @param backpack modèle pour connaître maxRows / maxCols
   * @return une instance de BackpackView
   */
  public static BackpackView initBackpackGraphics(int xOrigin, int yOrigin, int length, Backpack backpack) {
    Objects.requireNonNull(backpack);
    var rows = backpack.maxRows();
    var cols = backpack.maxCols();
    if (rows <= 0 || cols <= 0) {
      throw new IllegalArgumentException("invalid backpack dimensions");
    }
    var squareSize = length / rows; // taille (en pixels) d'une cellule
    var width = cols * squareSize;
    return new BackpackView(xOrigin, yOrigin, length, width, squareSize);
  }

  // ---------------------------------------------------------------------------
  // Helpers conversion coordonnées <-> indices
  // ---------------------------------------------------------------------------

  /**
   * Throws exception if the value is not in the required range.
   *
   * @param min   Minimal acceptable value.
   * @param value Value being tested.
   * @param max   Maximal acceptable value.
   */
  private static void checkRange(double min, double value, double max) {
    if (value < min || value > max) {
      throw new IllegalArgumentException("Invalid coordinate: " + value);
    }
  }

  /**
   * Gets row or column number based on the given coordinate and the origin of the
   * display area for this coordinate.
   *
   * @param coord  Coordinate whose row / column we want to know.
   * @param origin Origin coordinate of the display area.
   * @return Row / column index that was pointed at by coord.
   */
  private int indexFromRealCoord(float coord, int origin) {
    return (int) ((coord - origin) / squareSize);
  }

  /**
   * Gets base coordinate for the given row / column.
   *
   * @param index  Index of the row / column.
   * @param origin Base coordinate of the display area.
   * @return Base coordinate of the row / column.
   */
  private float realCoordFromIndex(int index, int origin) {
    return origin + index * squareSize;
  }

  private float xFromColumn(int column) {
    return realCoordFromIndex(column, xOrigin);
  }

  private float yFromRow(int row) {
    return realCoordFromIndex(row, yOrigin);
  }

  /**
   * Transforms a real y-coordinate into the index of the corresponding row.
   *
   * @param y a float y-coordinate
   * @return the index of the corresponding row.
   * @throws IllegalArgumentException if the float coordinate does not fit
   *                                  in the view area.
   */
  public int rowFromY(float y) {
    checkRange(yOrigin, y, yOrigin + height);
    return indexFromRealCoord(y, yOrigin);
  }

  /**
   * Transforms a real x-coordinate into the index of the corresponding column.
   *
   * @param x a float x-coordinate
   * @return the index of the corresponding column.
   * @throws IllegalArgumentException if the float coordinate does not fit
   *                                  in the view area.
   */
  public int columnFromX(float x) {
    checkRange(xOrigin, x, xOrigin + width);
    return indexFromRealCoord(x, xOrigin);
  }

  // ---------------------------------------------------------------------------
  // Dessin
  // ---------------------------------------------------------------------------

  /**
   * Dessine la grille (cases actives / inactives) du backpack.
   *
   * @param graphics moteur graphique
   * @param backpack modèle
   */
  private void drawGrid(Graphics2D graphics, Backpack backpack) {
    var rows = backpack.maxRows();
    var cols = backpack.maxCols();

    for (int r = 0; r < rows; r++) {
      for (int c = 0; c < cols; c++) {
        var x = xFromColumn(c);
        var y = yFromRow(r);
        var rect = new Rectangle2D.Float(x, y, squareSize, squareSize);

        if (backpack.isActiveCell(r, c)) {
          graphics.setColor(ACTIVE_FILL);
          graphics.fill(rect);
          graphics.setColor(ACTIVE_BORDER);
        } else {
          graphics.setColor(INACTIVE_FILL);
          graphics.fill(rect);
          graphics.setColor(INACTIVE_BORDER);
        }
        graphics.draw(rect);
      }
    }
  }

  /**
   * Dessine les équipements présents dans le backpack.
   *
   * @param graphics moteur graphique
   * @param backpack modèle
   */
  private void drawItems(Graphics2D graphics, Backpack backpack) {
    graphics.setStroke(new BasicStroke(2f));

    for (Equipment equipment : backpack.getEquipments()) {
      Position topLeft = backpack.getPosition(equipment);
      if (topLeft == null) {
        continue;
      }

      int baseRow = topLeft.row();
      int baseCol = topLeft.col();

      var shape = equipment.getCurrentShape();
      var occupied = shape.getOccupiedPositions();

      // couleur suivant le type d'item
      graphics.setColor(colorFor(equipment.item()));
      for (var rel : occupied) {
        int r = baseRow + rel.row();
        int c = baseCol + rel.col();
        var x = xFromColumn(c);
        var y = yFromRow(r);
        graphics.fill(new Rectangle2D.Float(x, y, squareSize, squareSize));
      }

      // bordure
      graphics.setColor(Color.BLACK);
      for (var rel : occupied) {
        int r = baseRow + rel.row();
        int c = baseCol + rel.col();
        var x = xFromColumn(c);
        var y = yFromRow(r);
        graphics.draw(new Rectangle2D.Float(x, y, squareSize, squareSize));
      }

      // nom (en haut à gauche de la "bounding box" de l'item)
      graphics.setColor(Color.WHITE);
      var textX = xFromColumn(baseCol) + 4;
      var textY = yFromRow(baseRow) + 14;
      graphics.drawString(equipment.item().getName(), textX, textY);
    }
  }

  /**
   * Dessine la zone du backpack : fond + grille + items.
   *
   * @param graphics moteur graphique
   * @param backpack modèle
   */
  private void draw(Graphics2D graphics, Backpack backpack) {
    // fond de la zone du sac (à la manière de SimpleGameView)
    graphics.setColor(Color.DARK_GRAY);
    graphics.fill(new Rectangle2D.Float(xOrigin, yOrigin, width, height));

    drawGrid(graphics, backpack);
    drawItems(graphics, backpack);
  }

  /**
   * Méthode statique utilitaire, sur le modèle de SimpleGameView.draw(...).
   *
   * @param context  contexte Zen
   * @param backpack modèle
   * @param view     vue déjà initialisée
   */
  public static void draw(ApplicationContext context, Backpack backpack, BackpackView view) {
    Objects.requireNonNull(context);
    Objects.requireNonNull(backpack);
    Objects.requireNonNull(view);
    context.renderFrame(graphics -> view.draw(graphics, backpack)); // do not modify pattern
  }

  // ---------------------------------------------------------------------------
  // Couleur par type d'item
  // ---------------------------------------------------------------------------

  /**
   * Map simple type d'item -> couleur.
   */
  private static Color colorFor(Item item) {
    String name = item.getClass().getSimpleName();
    return switch (name) {
      case "Sword"     -> new Color(200, 80, 80);
      case "Shield"    -> new Color(80, 120, 200);
      case "Armor"     -> new Color(120, 120, 120);
      case "ManaStone" -> new Color(120, 60, 180);
      case "Gold"      -> new Color(200, 170, 40);
      case "Hatchet"   -> new Color(210, 110, 60);
      case "Curse"     -> new Color(120, 20, 20);
      default          -> new Color(100, 100, 140);
    };
  }
}
