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

public record BackpackView(int xOrigin, int yOrigin, int height, int width, int squareSize) {

  private static final Color ACTIVE_FILL = Color.WHITE;
  private static final Color ACTIVE_BORDER = Color.BLACK;
  private static final Color INACTIVE_FILL = Color.LIGHT_GRAY;
  private static final Color INACTIVE_BORDER = Color.GRAY;

  public BackpackView {
    if (squareSize <= 0) {
      throw new IllegalArgumentException("squareSize must be > 0");
    }
    if (height <= 0 || width <= 0) {
      throw new IllegalArgumentException("invalid grid dimensions");
    }
  }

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
    if (value < min || value > max) {
      throw new IllegalArgumentException("Invalid coordinate: " + value);
    }
  }

  private int indexFromRealCoord(float coord, int origin) {
    return (int) ((coord - origin) / squareSize);
  }

  private float realCoordFromIndex(int index, int origin) {
    return origin + index * squareSize;
  }

  private float xFromColumn(int column) {
    return realCoordFromIndex(column, xOrigin);
  }

  private float yFromRow(int row) {
    return realCoordFromIndex(row, yOrigin);
  }

  public int rowFromY(float y) {
    checkRange(yOrigin, y, yOrigin + height);
    return indexFromRealCoord(y, yOrigin);
  }

  public int columnFromX(float x) {
    checkRange(xOrigin, x, xOrigin + width);
    return indexFromRealCoord(x, xOrigin);
  }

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

      graphics.setColor(Color.LIGHT_GRAY);
      for (var rel : occupied) {
        int r = baseRow + rel.row();
        int c = baseCol + rel.col();
        var x = xFromColumn(c);
        var y = yFromRow(r);
        graphics.fill(new Rectangle2D.Float(x, y, squareSize, squareSize));
      }

      graphics.setColor(Color.BLACK);
      for (var rel : occupied) {
        int r = baseRow + rel.row();
        int c = baseCol + rel.col();
        var x = xFromColumn(c);
        var y = yFromRow(r);
        graphics.draw(new Rectangle2D.Float(x, y, squareSize, squareSize));
      }

      graphics.setColor(Color.BLACK);
      var textX = xFromColumn(baseCol) + 4;
      var textY = yFromRow(baseRow) + 14;
      graphics.drawString(equipment.item().getName().substring(0, 1), textX, textY);
    }
  }

  public void draw(Graphics2D graphics, Backpack backpack) {
    graphics.setColor(Color.WHITE);
    graphics.fill(new Rectangle2D.Float(xOrigin, yOrigin, width, height));

    drawGrid(graphics, backpack);
    drawItems(graphics, backpack);
  }

  public static void draw(ApplicationContext context, Backpack backpack, BackpackView view) {
    Objects.requireNonNull(context);
    Objects.requireNonNull(backpack);
    Objects.requireNonNull(view);
    context.renderFrame(graphics -> view.draw(graphics, backpack));
  }
}
