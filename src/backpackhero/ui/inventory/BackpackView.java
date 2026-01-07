package backpackhero.ui.inventory;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.util.Objects;

import backpackhero.model.Backpack;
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
import backpackhero.model.item.HeartGem;
import backpackhero.model.item.MagicWeapon;
import backpackhero.model.item.PoisonDagger;
import backpackhero.model.item.RagePotion;
import backpackhero.model.item.Key;

/**
 * View component for rendering the hero's backpack grid.
 * Handles coordinate conversion between screen pixels and grid cells,
 * and draws the grid with equipped items.
 *
 * @param xOrigin    left edge of the view area
 * @param yOrigin    top edge of the view area
 * @param height     total height in pixels
 * @param width      total width in pixels
 * @param squareSize pixel size of each cell
 */
public record BackpackView(int xOrigin, int yOrigin, int height, int width, int squareSize) {

  private static final Color ACTIVE_FILL = new Color(64, 80, 64);
  private static final Color ACTIVE_BORDER = new Color(140, 200, 140);
  private static final Color INACTIVE_FILL = new Color(40, 40, 40);
  private static final Color INACTIVE_BORDER = new Color(90, 90, 90);

  public BackpackView {
    if (squareSize <= 0) {
      throw new IllegalArgumentException("squareSize must be > 0");
    }
    if (height <= 0 || width <= 0) {
      throw new IllegalArgumentException("invalid grid dimensions");
    }
  }

  /**
   * Factory method to create a BackpackView sized for a given backpack.
   *
   * @param xOrigin  x-coordinate of top-left corner
   * @param yOrigin  y-coordinate of top-left corner
   * @param length   total available height
   * @param backpack the backpack model
   * @return configured BackpackView
   */
  public static BackpackView initBackpackGraphics(int xOrigin, int yOrigin, int length, Backpack backpack) {
    Objects.requireNonNull(backpack);
    var rows = backpack.maxRows();
    var cols = backpack.maxCols();
    if (rows <= 0 || cols <= 0) {
      throw new IllegalArgumentException("invalid backpack dimensions");
    }
    var squareSize = length / rows;
    var width = cols * squareSize;
    return new BackpackView(xOrigin, yOrigin, length, width, squareSize);
  }

  private static void checkRange(double min, double value, double max) {
    if (value < min || value >= max) {
      throw new IllegalArgumentException("Invalid coordinate: " + value);
    }
  }

  private int indexFromRealCoord(int coord, int origin) {
    return (int) ((coord - origin) / squareSize);
  }

  /**
   * Returns the cell size in pixels.
   *
   * @return pixel dimension of one cell
   */
  public int cellSize() {
    return squareSize;
  }

  private int realCoordFromIndex(int index, int origin) {

    return origin + index * squareSize;
  }

  /**
   * Returns the x-coordinate of the given column.
   *
   * @param column column index
   * @return x-coordinate of the column
   */
  public int xFromColumn(int column) {
    return realCoordFromIndex(column, xOrigin);
  }

  /**
   * Returns the y-coordinate of the given row.
   *
   * @param row row index
   * @return y-coordinate of the row
   */
  public int yFromRow(int row) {
    return realCoordFromIndex(row, yOrigin);
  }

  /**
   * Converts y-coordinate to row index.
   *
   * @param y pixel y-coordinate
   * @return row index
   */
  public int rowFromY(int y) {
    checkRange(yOrigin, y, yOrigin + height);
    return indexFromRealCoord(y, yOrigin);
  }

  /**
   * Converts x-coordinate to column index.
   *
   * @param x pixel x-coordinate
   * @return column index
   */
  public int columnFromX(int x) {
    checkRange(xOrigin, x, xOrigin + width);
    return indexFromRealCoord(x, xOrigin);
  }

  private void drawGrid(Graphics2D graphics, Backpack backpack) {
    var rows = backpack.maxRows();
    var cols = backpack.maxCols();

    for (var r = 0; r < rows; r++) {
      for (var c = 0; c < cols; c++) {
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

  private void drawItems(Graphics2D graphics, Backpack backpack) {
    graphics.setStroke(new BasicStroke(2f));
    for (Equipment equipment : backpack.getEquipments()) {
      drawEquipment(graphics, backpack, equipment);
    }
  }

  private void drawEquipment(Graphics2D graphics, Backpack backpack, Equipment equipment) {
    var topLeft = backpack.getPosition(equipment);
    if (topLeft == null)
      return;

    var baseRow = topLeft.row();
    var baseCol = topLeft.col();
    var occupied = equipment.getCurrentShape().getOccupiedPositions();

    graphics.setColor(colorFor(equipment.item()));
    for (var rel : occupied) {
      fillCell(graphics, baseRow + rel.row(), baseCol + rel.col());
    }
    graphics.setColor(Color.BLACK);
    for (var rel : occupied) {
      drawCellBorder(graphics, baseRow + rel.row(), baseCol + rel.col());
    }
    graphics.setColor(Color.WHITE);
    var textX = xFromColumn(baseCol) + 4;
    var textY = yFromRow(baseRow) + 14;

    var label = equipment.item().getName();
    graphics.drawString(label, textX, textY);

    // Draw stats on second line
    var stats = equipment.item().getShortStats();
    if (!stats.isEmpty()) {
      graphics.drawString(stats, textX, textY + 12);
    }
  }

  private void fillCell(Graphics2D g, int r, int c) {
    g.fill(new Rectangle2D.Float(xFromColumn(c), yFromRow(r), squareSize, squareSize));
  }

  private void drawCellBorder(Graphics2D g, int r, int c) {
    g.draw(new Rectangle2D.Float(xFromColumn(c), yFromRow(r), squareSize, squareSize));
  }

  /**
   * Renders the backpack grid and items.
   *
   * @param graphics Graphics2D context
   * @param backpack the backpack model
   */
  public void draw(Graphics2D graphics, Backpack backpack) {
    Objects.requireNonNull(graphics, "graphics");
    Objects.requireNonNull(backpack, "backpack");
    graphics.setColor(Color.DARK_GRAY);
    graphics.fill(new Rectangle2D.Float(xOrigin, yOrigin, width, height));

    drawGrid(graphics, backpack);
    drawItems(graphics, backpack);
  }

  /**
   * Returns an appropriate color for an item type.
   *
   * @param item the item
   * @return corresponding display color
   */
  public static Color colorFor(Item item) {
    Objects.requireNonNull(item, "item");
    return switch (item) {
      case Sword _ -> new Color(200, 80, 80);
      case Shield _ -> new Color(80, 120, 200);
      case Armor _ -> new Color(120, 120, 120);
      case ManaStone _ -> new Color(120, 60, 180);
      case Gold _ -> new Color(200, 170, 40);
      case Hatchet _ -> new Color(210, 110, 60);
      case Curse _ -> new Color(120, 20, 20);
      case Dart _ -> new Color(140, 140, 180); // blueish grey
      case MagicWeapon _ -> new Color(180, 100, 220); // purple/pink
      case HealthPotion _ -> new Color(50, 180, 100); // green
      case HeartGem _ -> new Color(220, 50, 100); // pinkish red for heart
      case PoisonDagger _ -> new Color(100, 120, 30); // khaki/poison green
      case RagePotion _ -> new Color(255, 69, 0); // Orange Red
      case Key _ -> new Color(255, 255, 255); // white
    };
  }
}
