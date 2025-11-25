package backpackhero.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.util.Objects;
import com.github.forax.zen.ApplicationContext;
import backpackhero.model.Floor;
import backpackhero.model.Room;
import backpackhero.model.RoomType;

public record FloorView(int xOrigin, int yOrigin, int height, int width, int squareSize) {
    private static final Color BG_COLOR = Color.BLACK;

    public FloorView {
        if (squareSize <= 0)
            throw new IllegalArgumentException("squareSize > 0");
    }

    // Initializes the view parameters based on available screen space
    public static FloorView initFloorGraphics(int xOrigin, int yOrigin, int maxWidth, int maxHeight, Floor floor) {
        Objects.requireNonNull(floor);
        int rows = floor.getGrid().length;
        int cols = floor.getGrid()[0].length;

        // Calculate max possible square size to fit in width and height
        int sizeByWidth = maxWidth / cols;
        int sizeByHeight = maxHeight / rows;
        // Choose the smaller size to ensure it fits both dimensions
        int squareSize = Math.min(sizeByWidth, sizeByHeight);

        int width = cols * squareSize;
        int height = rows * squareSize;

        return new FloorView(xOrigin, yOrigin, height, width, squareSize);
    }

    // Helper to calculate X pixel coordinate from column index
    private float xFromCol(int c) {
        return xOrigin + c * squareSize;
    }

    // Helper to calculate Y pixel coordinate from row index
    private float yFromRow(int r) {
        return yOrigin + r * squareSize;
    }

    // Main method to draw the entire grid
    private void drawGrid(Graphics2D g, Floor floor) {
        Room[][] grid = floor.getGrid();
        for (int r = 0; r < grid.length; r++) {
            drawRow(g, floor, grid, r);
        }
    }

    // Draws a single row of the grid
    private void drawRow(Graphics2D g, Floor floor, Room[][] grid, int r) {
        for (int c = 0; c < grid[0].length; c++) {
            drawCell(g, floor, grid[r][c], r, c);
        }
    }

    // Draws a single cell (room or empty space)
    private void drawCell(Graphics2D g, Floor floor, Room room, int r, int c) {
        if (room == null)
            return; // Skip empty cells (background is already black)

        float x = xFromCol(c);
        float y = yFromRow(r);

        // 1. Draw the room shape (walls and doors)
        drawRoomShape(g, room, x, y);

        // 2. Highlight if it's the current player room
        highlightIfCurrent(g, floor, room, x, y);

        // 3. Draw the room type label (e.g., 'E' for Enemy)
        drawLabel(g, room, x, y);
    }

    // Draws the room body and its door connections
    private void drawRoomShape(Graphics2D g, Room room, float x, float y) {
        g.setColor(colorFor(room.getType()));
        int gap = squareSize / 8; // Thickness of the wall
        int innerSize = squareSize - 2 * gap;

        // Draw central room area
        g.fillRect((int) x + gap, (int) y + gap, innerSize, innerSize);

        // Draw connections (doors) by filling the gaps
        if (room.hasDoor(0))
            g.fillRect((int) x + gap, (int) y, innerSize, gap); // UP
        if (room.hasDoor(1))
            g.fillRect((int) x + gap, (int) y + squareSize - gap, innerSize, gap); // DOWN
        if (room.hasDoor(2))
            g.fillRect((int) x, (int) y + gap, gap, innerSize); // LEFT
        if (room.hasDoor(3))
            g.fillRect((int) x + squareSize - gap, (int) y + gap, gap, innerSize); // RIGHT
    }

    // Draws a highlight border if the room is the current one
    private void highlightIfCurrent(Graphics2D g, Floor floor, Room room, float x, float y) {
        if (room == floor.getCurrentRoom()) {
            g.setColor(Color.WHITE);
            g.setStroke(new BasicStroke(2f));
            int gap = squareSize / 8;
            // Draw border slightly inside the room
            g.drawRect((int) x + gap + 2, (int) y + gap + 2, squareSize - 2 * gap - 4, squareSize - 2 * gap - 4);
            g.setStroke(new BasicStroke(1f));
        }
    }

    // Draws the text label for the room type
    private void drawLabel(Graphics2D g, Room room, float x, float y) {
        g.setColor(Color.WHITE);
        // Center the text
        g.drawString(room.getType().name().substring(0, 1), x + squareSize / 2 - 4, y + squareSize / 2 + 4);
    }

    // Entry point for drawing the view
    private void draw(Graphics2D g, Floor floor) {
        // Fill background
        g.setColor(BG_COLOR);
        g.fill(new Rectangle2D.Float(xOrigin, yOrigin, width, height));
        // Draw grid content
        drawGrid(g, floor);
    }

    // Static method to render the frame using Zen context
    public static void draw(ApplicationContext ctx, Floor floor, FloorView view) {
        Objects.requireNonNull(ctx);
        Objects.requireNonNull(floor);
        Objects.requireNonNull(view);
        ctx.renderFrame(g -> view.draw(g, floor));
    }

    // Maps RoomType to a specific Color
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
