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
import backpackhero.model.item.Sword;
import backpackhero.model.item.Armor;
import backpackhero.model.item.Shield;
import backpackhero.model.item.Curse;
import backpackhero.model.item.Dart;
import backpackhero.model.item.Gold;
import backpackhero.model.item.Hatchet;
import backpackhero.model.item.HealthPotion;
import backpackhero.model.item.ManaStone;
import backpackhero.model.item.MagicStuff;

/**
 * BackpackView handles:
 * - index conversion (row/column) <-> real coordinates,
 * - displaying the backpack grid,
 * - displaying the equipment.
 */
public record BackpackView(int xOrigin, int yOrigin, int height, int width, int squareSize) {

  private static final Color ACTIVE_FILL = new Color(64, 80, 64);
  private static final Color ACTIVE_BORDER = new Color(140, 200, 140);
  private static final Color INACTIVE_FILL = new Color(40, 40, 40);
  private static final Color INACTIVE_BORDER = new Color(90, 90, 90);

  /**
   * canonical constructor with some checks.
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
   * initializes a backpack view from an origin (xOrigin, yOrigin)
   * and a length (square of side length) which will serve as height.
   * 
   * same idea as SimpleGameView.initGameGraphics :
   * - height = length,
   * - width = nbColonnes * squareSize.
   * 
   * @param xOrigin  x-coordinate of the top-left corner of the display area
   * @param yOrigin  y-coordinate of the top-left corner of the display area
   * @param length   total height of the display area
   * @param backpack model to know maxRows / maxCols
   * @return a BackpackView instance
   */
  public static BackpackView initBackpackGraphics(int xOrigin, int yOrigin, int length, Backpack backpack) {
    // initializes the backpack graphics
    Objects.requireNonNull(backpack);
    var rows = backpack.maxRows();
    var cols = backpack.maxCols();
    if (rows <= 0 || cols <= 0) {
      throw new IllegalArgumentException("invalid backpack dimensions");
    }
    var squareSize = length / rows; // size (in pixels) of a cell
    var width = cols * squareSize;
    return new BackpackView(xOrigin, yOrigin, length, width, squareSize);
  }

  // ---------------------------------------------------------------------------
  // helpers coordinate <-> index conversion
  // ---------------------------------------------------------------------------

  /**
   * throws exception if the value is not in the required range.
   *
   * @param min   minimal acceptable value.
   * @param value value being tested.
   * @param max   maximal acceptable value.
   */
  private static void checkRange(double min, double value, double max) {
    // validates that the value is within the range
    if (value < min || value > max) {
      throw new IllegalArgumentException("Invalid coordinate: " + value);
    }
  }

  /**
   * gets row or column number based on the given coordinate and the origin of the
   * display area for this coordinate.
   *
   * @param coord  coordinate whose row / column we want to know.
   * @param origin origin coordinate of the display area.
   * @return row / column index that was pointed at by coord.
   */
  private int indexFromRealCoord(int coord, int origin) {
    // converts real coordinate to grid index
    return (int) ((coord - origin) / squareSize);
  }

  /**
   * gets base coordinate for the given row / column.
   *
   * @param index  index of the row / column.
   * @param origin base coordinate of the display area.
   * @return base coordinate of the row / column.
   */
  public int cellSize() {
    return squareSize;
  }

  private int realCoordFromIndex(int index, int origin) {
    // converts grid index to real coordinate
    return origin + index * squareSize;
  }

  public int xFromColumn(int column) {
    return realCoordFromIndex(column, xOrigin);
  }

  public int yFromRow(int row) {
    return realCoordFromIndex(row, yOrigin);
  }

  /**
   * transforms a real y-coordinate into the index of the corresponding row.
   *
   * @param y a int y-coordinate
   * @return the index of the corresponding row.
   * @throws IllegalArgumentException if the int coordinate does not fit
   *                                  in the view area.
   */
  public int rowFromY(int y) {
    // converts y-coordinate to row index
    checkRange(yOrigin, y, yOrigin + height);
    return indexFromRealCoord(y, yOrigin);
  }

  /**
   * transforms a real x-coordinate into the index of the corresponding column.
   *
   * @param x a int x-coordinate
   * @return the index of the corresponding column.
   * @throws IllegalArgumentException if the int coordinate does not fit
   *                                  in the view area.
   */
  public int columnFromX(int x) {
    // converts x-coordinate to column index
    checkRange(xOrigin, x, xOrigin + width);
    return indexFromRealCoord(x, xOrigin);
  }

  // ---------------------------------------------------------------------------
  // drawing
  // ---------------------------------------------------------------------------

  /**
   * draws the backpack grid (active / inactive cells).
   *
   * @param graphics graphics engine
   * @param backpack model
   */
  private void drawGrid(Graphics2D graphics, Backpack backpack) {
    // draws the backpack grid cells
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
   * draws the equipment present in the backpack.
   *
   * @param graphics graphics engine
   * @param backpack model
   */
  private void drawItems(Graphics2D graphics, Backpack backpack) {
    // draws all items in the backpack
    graphics.setStroke(new BasicStroke(2f));
    for (Equipment equipment : backpack.getEquipments()) {
      drawEquipment(graphics, backpack, equipment);
    }
  }

  private void drawEquipment(Graphics2D graphics, Backpack backpack, Equipment equipment) {
    Position topLeft = backpack.getPosition(equipment);
    if (topLeft == null)
      return;

    int baseRow = topLeft.row();
    int baseCol = topLeft.col();
    var occupied = equipment.getCurrentShape().getOccupiedPositions();

    // fill
    graphics.setColor(colorFor(equipment.item()));
    for (var rel : occupied) {
      fillCell(graphics, baseRow + rel.row(), baseCol + rel.col());
    }

    // border
    graphics.setColor(Color.BLACK);
    for (var rel : occupied) {
      drawCellBorder(graphics, baseRow + rel.row(), baseCol + rel.col());
    }

    // name
    graphics.setColor(Color.WHITE);
    var textX = xFromColumn(baseCol) + 4;
    var textY = yFromRow(baseRow) + 14;

    String label = equipment.item().getName();
    switch (equipment.item()) {
      case backpackhero.model.item.Gold g -> label += " (" + g.getAmount() + ")";
      default -> {
      }
    }
    graphics.drawString(label, textX, textY);
  }

  private void fillCell(Graphics2D g, int r, int c) {
    g.fill(new Rectangle2D.Float(xFromColumn(c), yFromRow(r), squareSize, squareSize));
  }

  private void drawCellBorder(Graphics2D g, int r, int c) {
    g.draw(new Rectangle2D.Float(xFromColumn(c), yFromRow(r), squareSize, squareSize));
  }

  /**
   * draws the backpack area: background + grid + items.
   *
   * @param graphics graphics engine
   * @param backpack model
   */
  public void draw(Graphics2D graphics, Backpack backpack) {
    // renders the backpack view
    // background of the bag area (like SimpleGameView)
    graphics.setColor(Color.DARK_GRAY);
    graphics.fill(new Rectangle2D.Float(xOrigin, yOrigin, width, height));

    drawGrid(graphics, backpack);
    drawItems(graphics, backpack);
  }

  /**
   * static utility method, based on the SimpleGameView.draw(...) model.
   *
   * @param context  Zen context
   * @param backpack model
   * @param view     already initialized view
   */
  public static void draw(ApplicationContext context, Backpack backpack, BackpackView view) {
    Objects.requireNonNull(context);
    Objects.requireNonNull(backpack);
    Objects.requireNonNull(view);
    context.renderFrame(graphics -> view.draw(graphics, backpack)); // do not modify pattern
  }

  // ---------------------------------------------------------------------------
  // color by item type
  // ---------------------------------------------------------------------------

  /**
   * simple map item type -> color.
   */
  public static Color colorFor(Item item) {
    // returns the color for a given item type
    return switch (item) {
      case Sword _ -> new Color(200, 80, 80);
      case Shield _ -> new Color(80, 120, 200);
      case Armor _ -> new Color(120, 120, 120);
      case ManaStone _ -> new Color(120, 60, 180);
      case Gold _ -> new Color(200, 170, 40);
      case Hatchet _ -> new Color(210, 110, 60);
      case Curse _ -> new Color(120, 20, 20);
      case Dart _ -> new Color(140, 140, 180); // blueish grey
      case MagicStuff _ -> new Color(180, 100, 220); // purple/pink
      case HealthPotion _ -> new Color(50, 180, 100); // green
    };
  }
}
