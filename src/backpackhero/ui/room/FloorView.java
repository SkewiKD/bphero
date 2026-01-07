package backpackhero.ui.room;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.util.Objects;
import com.github.forax.zen.ApplicationContext;
import backpackhero.model.Direction;
import backpackhero.model.Floor;
import backpackhero.model.Room;
import backpackhero.model.RoomType;

import backpackhero.ui.App;
import backpackhero.ui.BackgroundType;
import backpackhero.ui.ViewUtils;

/**
 * View component for rendering a dungeon floor map.
 * Displays rooms as colored shapes with door connections.
 * Highlights the current room.
 *
 * @param xOrigin      left edge
 * @param yOrigin      top edge
 * @param height       total height in pixels
 * @param width        total width in pixels
 * @param screenWidth  full screen width for background
 * @param screenHeight full screen height for background
 * @param squareSize   pixel size of each room cell
 */
public record FloorView(int xOrigin, int yOrigin, int height, int width, int squareSize, int screenWidth,
        int screenHeight) {

    public FloorView {
        if (squareSize <= 0) {
            throw new IllegalArgumentException("squareSize > 0");
        }
        if (height <= 0 || width <= 0) {
            throw new IllegalArgumentException("invalid grid dimensions");
        }
    }

    /**
     * Factory to create a FloorView for rendering.
     *
     * @param xOrigin      x-coordinate origin
     * @param yOrigin      y-coordinate origin
     * @param maxWidth     maximum available width for grid
     * @param maxHeight    maximum available height for grid
     * @param floor        the floor model
     * @param screenWidth  full screen width for background
     * @param screenHeight full screen height for background
     * @return configured FloorView
     */
    public static FloorView initFloorGraphics(int xOrigin, int yOrigin, int maxWidth, int maxHeight,
            Floor floor, int screenWidth, int screenHeight) {
        Objects.requireNonNull(floor);
        var rows = floor.getGrid().length;
        var cols = floor.getGrid()[0].length;

        var sizeByWidth = maxWidth / cols;
        var sizeByHeight = maxHeight / rows;
        var squareSize = Math.min(sizeByWidth, sizeByHeight);

        var width = cols * squareSize;
        var height = rows * squareSize;

        return new FloorView(xOrigin, yOrigin, height, width, squareSize, screenWidth, screenHeight);
    }

    private static void checkRange(double min, double value, double max) {
        if (value < min || value > max) {
            throw new IllegalArgumentException("Invalid coordinate: " + value);
        }
    }

    private int indexFromRealCoord(int coord, int origin) {
        return (coord - origin) / squareSize;
    }

    private int realCoordFromIndex(int index, int origin) {
        return origin + index * squareSize;
    }

    private int xFromCol(int c) {
        return realCoordFromIndex(c, xOrigin);
    }

    private int yFromRow(int r) {
        return realCoordFromIndex(r, yOrigin);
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

    private void drawGrid(Graphics2D g, Floor floor) {
        var grid = floor.getGrid();
        for (var r = 0; r < grid.length; r++) {
            drawRow(g, floor, grid, r);
        }
    }

    private void drawRow(Graphics2D g, Floor floor, Room[][] grid, int r) {
        for (var c = 0; c < grid[0].length; c++) {
            drawCell(g, floor, grid[r][c], r, c);
        }
    }

    private void drawCell(Graphics2D g, Floor floor, Room room, int r, int c) {
        if (room == null)
            return;

        var x = xFromCol(c);
        var y = yFromRow(r);
        drawRoomShape(g, room, x, y);
        highlightIfCurrent(g, floor, room, x, y);
        drawLabel(g, room, x, y);
    }

    private void drawRoomShape(Graphics2D g, Room room, int x, int y) {
        g.setColor(colorFor(room.getType()));
        var gap = squareSize / 8;
        var innerSize = squareSize - 2 * gap;

        g.fillRect(x + gap, y + gap, innerSize, innerSize);

        if (room.hasDoor(Direction.UP))
            g.fillRect(x + gap, y, innerSize, gap);
        if (room.hasDoor(Direction.DOWN))
            g.fillRect(x + gap, y + squareSize - gap, innerSize, gap);
        if (room.hasDoor(Direction.LEFT))
            g.fillRect(x, y + gap, gap, innerSize);
        if (room.hasDoor(Direction.RIGHT))
            g.fillRect(x + squareSize - gap, y + gap, gap, innerSize);
    }

    private void highlightIfCurrent(Graphics2D g, Floor floor, Room room, int x, int y) {
        if (room == floor.getCurrentRoom()) {
            g.setColor(Color.WHITE);
            g.setStroke(new BasicStroke(2f));
            var gap = squareSize / 8;
            g.drawRect(x + gap + 2, y + gap + 2, squareSize - 2 * gap - 4, squareSize - 2 * gap - 4);
            g.setStroke(new BasicStroke(1f));
        }
    }

    private void drawLabel(Graphics2D g, Room room, int x, int y) {
        g.setColor(Color.WHITE);
        g.drawString(room.getType().name().substring(0, 1), x + squareSize / 2 - 4, y + squareSize / 2 + 4);
    }

    /**
     * Returns the inventory button bounds.
     *
     * @param width  screen width
     * @param height screen height
     * @return button rectangle
     */
    public static Rectangle2D.Float getInventoryButton(int width, int height) {
        return new Rectangle2D.Float(width - 150, 50, 100, 30);
    }

    private void draw(Graphics2D g, Floor floor) {
        // Draw corridor background image using actual screen dimensions
        var corridorBackground = App.getBackgrounds().image(BackgroundType.CORRIDOR);
        ViewUtils.drawBackground(g, corridorBackground, screenWidth, screenHeight);

        drawGrid(g, floor);
        drawInventoryButton(g);
    }

    private void drawInventoryButton(Graphics2D g) {
        var btn = getInventoryButton(width + 2 * xOrigin, height + 2 * yOrigin);
        g.setColor(Color.LIGHT_GRAY);
        g.fill(btn);
        g.setColor(Color.BLACK);
        g.draw(btn);
        g.drawString("Inventory (I)", btn.x + 20, btn.y + 20);
    }

    /**
     * Static utility to render via ApplicationContext.
     *
     * @param ctx   Zen5 application context
     * @param floor the floor model
     * @param view  the view instance
     */
    public static void draw(ApplicationContext ctx, Floor floor, FloorView view) {
        Objects.requireNonNull(ctx);
        Objects.requireNonNull(floor);
        Objects.requireNonNull(view);
        ctx.renderFrame(g -> view.draw(g, floor));
    }

    private static Color colorFor(RoomType type) {
        return switch (type) {
            case CORRIDOR -> new Color(100, 100, 100);
            case ENEMY -> new Color(200, 50, 50);
            case TREASURE -> new Color(200, 200, 50);
            case MERCHANT -> new Color(50, 200, 50);
            case HEALER -> new Color(200, 100, 200);
            case EXIT -> new Color(50, 50, 200);
            case SURPRISE -> new Color(200, 100, 50);
            case LOCKED_GATE -> new Color(50, 50, 50);
        };
    }
}
