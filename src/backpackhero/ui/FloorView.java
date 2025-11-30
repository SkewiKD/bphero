package backpackhero.ui;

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

public record FloorView(int xOrigin, int yOrigin, int height, int width, int squareSize) {
    private static final Color BG_COLOR = Color.BLACK;

    public FloorView {
        if (squareSize <= 0) {
            throw new IllegalArgumentException("squareSize > 0");
        }
        if (height <= 0 || width <= 0) {
            throw new IllegalArgumentException("invalid grid dimensions");
        }
    }

    public static FloorView initFloorGraphics(int xOrigin, int yOrigin, int maxWidth, int maxHeight, Floor floor) {
        Objects.requireNonNull(floor);
        int rows = floor.getGrid().length;
        int cols = floor.getGrid()[0].length;

        int sizeByWidth = maxWidth / cols;
        int sizeByHeight = maxHeight / rows;
        int squareSize = Math.min(sizeByWidth, sizeByHeight);

        int width = cols * squareSize;
        int height = rows * squareSize;

        return new FloorView(xOrigin, yOrigin, height, width, squareSize);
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

    private float xFromCol(int c) {
        return realCoordFromIndex(c, xOrigin);
    }

    private float yFromRow(int r) {
        return realCoordFromIndex(r, yOrigin);
    }

    public int rowFromY(float y) {
        checkRange(yOrigin, y, yOrigin + height);
        return indexFromRealCoord(y, yOrigin);
    }

    public int columnFromX(float x) {
        checkRange(xOrigin, x, xOrigin + width);
        return indexFromRealCoord(x, xOrigin);
    }

    private void drawGrid(Graphics2D g, Floor floor) {
        Room[][] grid = floor.getGrid();
        for (int r = 0; r < grid.length; r++) {
            drawRow(g, floor, grid, r);
        }
    }

    private void drawRow(Graphics2D g, Floor floor, Room[][] grid, int r) {
        for (int c = 0; c < grid[0].length; c++) {
            drawCell(g, floor, grid[r][c], r, c);
        }
    }

    private void drawCell(Graphics2D g, Floor floor, Room room, int r, int c) {
        if (room == null)
            return;

        float x = xFromCol(c);
        float y = yFromRow(r);
        drawRoomShape(g, room, x, y);
        highlightIfCurrent(g, floor, room, x, y);
        drawLabel(g, room, x, y);
    }

    private void drawRoomShape(Graphics2D g, Room room, float x, float y) {
        g.setColor(colorFor(room.getType()));
        int gap = squareSize / 8;
        int innerSize = squareSize - 2 * gap;

        // Center
        g.fillRect((int) x + gap, (int) y + gap, innerSize, innerSize);

        // Connections
        if (room.hasDoor(Direction.UP))
            g.fillRect((int) x + gap, (int) y, innerSize, gap); // UP /\
        if (room.hasDoor(Direction.DOWN))
            g.fillRect((int) x + gap, (int) y + squareSize - gap, innerSize, gap); // DOWN V
        if (room.hasDoor(Direction.LEFT))
            g.fillRect((int) x, (int) y + gap, gap, innerSize); // LEFT <--
        if (room.hasDoor(Direction.RIGHT))
            g.fillRect((int) x + squareSize - gap, (int) y + gap, gap, innerSize); // RIGHT -->
    }

    private void highlightIfCurrent(Graphics2D g, Floor floor, Room room, float x, float y) {
        if (room == floor.getCurrentRoom()) {
            g.setColor(Color.WHITE);
            g.setStroke(new BasicStroke(2f));
            int gap = squareSize / 8;
            g.drawRect((int) x + gap + 2, (int) y + gap + 2, squareSize - 2 * gap - 4, squareSize - 2 * gap - 4);
            g.setStroke(new BasicStroke(1f));
        }
    }

    private void drawLabel(Graphics2D g, Room room, float x, float y) {
        g.setColor(Color.WHITE);
        g.drawString(room.getType().name().substring(0, 1), x + squareSize / 2 - 4, y + squareSize / 2 + 4);
    }

    private void draw(Graphics2D g, Floor floor) {
        g.setColor(BG_COLOR);
        g.fill(new Rectangle2D.Float(0, 0, 3000, 2000));

        drawGrid(g, floor);
    }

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
            default -> Color.GRAY;
        };
    }
}
