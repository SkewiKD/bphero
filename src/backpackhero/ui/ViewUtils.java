package backpackhero.ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.util.List;
import java.util.Objects;

import com.github.forax.zen.KeyboardEvent;

import backpackhero.model.Backpack;
import backpackhero.model.item.Equipment;
import backpackhero.model.item.Curse;
import backpackhero.ui.inventory.FloatingItem;
import backpackhero.ui.inventory.ItemManagementState;
import backpackhero.ui.inventory.BackpackView;

/**
 * Shared utility methods for common UI operations.
 * 
 * Provides reusable functions for button drawing, coordinate validation,
 * item drop handling, held item management, and centered backpack view
 * creation.
 */
public final class ViewUtils {

    /**
     * Validates whether a grid position is within backpack bounds.
     *
     * @param bp  backpack model
     * @param row row index
     * @param col column index
     * @return {@code true} if within [0, maxRows) × [0, maxCols)
     */
    public static boolean isValidGridPos(Backpack bp, int row, int col) {
        Objects.requireNonNull(bp, "bp");
        return row >= 0 && row < bp.maxRows() && col >= 0 && col < bp.maxCols();
    }

    /**
     * Attempts to place an item at screen coordinates.
     * If placement fails but coordinates are valid, adds to floating items.
     * Uses grab offset from state to calculate actual top-left position.
     *
     * @param bpView        the backpack view
     * @param bp            backpack model
     * @param item          equipment to drop
     * @param x             screen x-coordinate
     * @param y             screen y-coordinate
     * @param floatingItems list to add displaced items
     * @param state         item management state containing grab offset
     * @return {@code true} if the item was handled (placed or floated)
     */
    public static boolean tryDrop(BackpackView bpView, Backpack bp, Equipment item,
            int x, int y, List<FloatingItem> floatingItems, ItemManagementState state) {
        Objects.requireNonNull(bpView, "bpView");
        Objects.requireNonNull(bp, "bp");
        Objects.requireNonNull(item, "item");
        Objects.requireNonNull(floatingItems, "floatingItems");
        Objects.requireNonNull(state, "state");
        try {
            var cursorRow = bpView.rowFromY(y);
            var cursorCol = bpView.columnFromX(x);
            // Calculate top-left position based on grab offset
            var row = cursorRow - state.getGrabOffsetRow();
            var col = cursorCol - state.getGrabOffsetCol();
            if (bp.canPlaceEquipment(item, row, col)) {
                bp.addEquipment(item, row, col);
                return true;
            }
            if (isValidGridPos(bp, row, col)) {
                floatingItems.add(new FloatingItem(item, row, col));
                return true;
            }
        } catch (IllegalArgumentException e) {
        }
        return false;
    }

    /**
     * Attempts to place floating items back into the backpack.
     *
     * @param bp    backpack model
     * @param items floating items to revalidate
     */
    public static void revalidateFloatingItems(Backpack bp, List<FloatingItem> items) {
        Objects.requireNonNull(bp, "bp");
        Objects.requireNonNull(items, "items");
        for (int i = items.size() - 1; i >= 0; i--) {
            var fi = items.get(i);
            if (bp.canPlaceEquipment(fi.equipment(), fi.row(), fi.col())) {
                bp.addEquipment(fi.equipment(), fi.row(), fi.col());
                items.remove(i);
            }
        }
    }

    /**
     * Draws a standard button with centered text.
     *
     * @param g    Graphics2D context
     * @param btn  button bounds
     * @param text label
     */
    public static void drawButton(Graphics2D g, Rectangle2D.Float btn, String text) {
        Objects.requireNonNull(g, "g");
        Objects.requireNonNull(btn, "btn");
        Objects.requireNonNull(text, "text");
        drawButton(g, btn, Color.LIGHT_GRAY, text);
    }

    /**
     * Draws a button with custom color and centered text.
     *
     * @param g     Graphics2D context
     * @param btn   button bounds
     * @param color fill color
     * @param text  label
     */
    public static void drawButton(Graphics2D g, Rectangle2D.Float btn, Color color, String text) {
        Objects.requireNonNull(g, "g");
        Objects.requireNonNull(btn, "btn");
        Objects.requireNonNull(color, "color");
        Objects.requireNonNull(text, "text");
        g.setColor(color);
        g.fill(btn);
        g.setColor(Color.WHITE);
        g.draw(btn);
        g.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 18));
        g.setColor(Color.BLACK);
        var textW = g.getFontMetrics().stringWidth(text);
        g.drawString(text, btn.x + (btn.width - textW) / 2, btn.y + 28);
    }

    /**
     * Returns the standard "Leave" button bounds (bottom-right corner).
     *
     * @param width  screen width
     * @param height screen height
     * @return Rectangle2D.Float for the leave button
     */
    public static Rectangle2D.Float getLeaveButton(int width, int height) {
        return new Rectangle2D.Float(width - 120, height - 60, 100, 40);
    }

    /**
     * Returns the standard "Trash" button bounds (above leave button).
     *
     * @param width  screen width
     * @param height screen height
     * @return Rectangle2D.Float for the trash button
     */
    public static Rectangle2D.Float getTrashButton(int width, int height) {
        return new Rectangle2D.Float(width - 120, height - 110, 100, 40);
    }

    /**
     * Returns the "Sell" button bounds (above trash button).
     * Only used in merchant view.
     *
     * @param width  screen width
     * @param height screen height
     * @return Rectangle2D.Float for the sell button
     */
    public static Rectangle2D.Float getSellButton(int width, int height) {
        return new Rectangle2D.Float(width - 120, height - 160, 100, 40);
    }

    /**
     * Draws text centered at the given coordinates.
     *
     * @param g    Graphics2D context
     * @param text string to draw
     * @param x    center x-coordinate
     * @param y    baseline y-coordinate
     */
    public static void drawCenteredString(Graphics2D g, String text, int x, int y) {
        Objects.requireNonNull(g, "g");
        Objects.requireNonNull(text, "text");
        var width = g.getFontMetrics().stringWidth(text);
        g.drawString(text, x - width / 2, y);
    }

    /**
     * Draws an item shape at arbitrary screen coordinates.
     *
     * @param g      Graphics2D context
     * @param bpView backpack view for cell sizing
     * @param item   equipment to draw
     * @param x      left x-coordinate
     * @param y      top y-coordinate
     * @param valid  whether to use normal or error coloring
     */
    public static void drawItemShape(Graphics2D g, BackpackView bpView, Equipment item,
            int x, int y, boolean valid) {
        Objects.requireNonNull(g, "g");
        Objects.requireNonNull(bpView, "bpView");
        Objects.requireNonNull(item, "item");
        var baseColor = valid ? BackpackView.colorFor(item.item()) : new Color(255, 0, 0, 150);
        drawShapeCells(g, item, x, y, bpView.cellSize(), baseColor);
    }

    private static void drawShapeCells(Graphics2D g, Equipment eq, int x, int y, int cellSize, Color fillColor) {
        var occupied = eq.getCurrentShape().getOccupiedPositions();
        for (var rel : occupied) {
            var cellX = x + rel.col() * cellSize;
            var cellY = y + rel.row() * cellSize;
            g.setColor(fillColor);
            g.fillRect(cellX, cellY, cellSize, cellSize);
            g.setColor(Color.WHITE);
            g.drawRect(cellX, cellY, cellSize, cellSize);
        }
    }

    /**
     * Draws a floating item at its intended grid position.
     *
     * @param g      Graphics2D context
     * @param bpView backpack view
     * @param fi     floating item to draw
     */
    public static void drawFloatingItem(Graphics2D g, BackpackView bpView, FloatingItem fi) {
        Objects.requireNonNull(g, "g");
        Objects.requireNonNull(bpView, "bpView");
        Objects.requireNonNull(fi, "fi");
        var drawX = bpView.xFromColumn(fi.col());
        var drawY = bpView.yFromRow(fi.row());
        drawItemShape(g, bpView, fi.equipment(), drawX, drawY, false);
    }

    /**
     * Creates a BackpackView centered on screen with specified proportions.
     *
     * @param width        screen width
     * @param height       screen height
     * @param bp           backpack model
     * @param scale        fraction of screen size (0.5 = 50%)
     * @param bottomMargin pixels above bottom edge
     * @return centered BackpackView
     */
    public static BackpackView createCenteredBackpackView(int width, int height, Backpack bp, double scale,
            int bottomMargin) {
        Objects.requireNonNull(bp, "bp");
        var bpHeight = (int) (Math.min(width, height) * scale);
        var tempView = BackpackView.initBackpackGraphics(0, 0, bpHeight, bp);
        var bpWidth = tempView.width();
        var bpX = (width - bpWidth) / 2;
        var bpY = height - bpHeight - bottomMargin;
        return BackpackView.initBackpackGraphics(bpX, bpY, bpHeight, bp);
    }

    /**
     * Draws a held item following the cursor with grid snapping.
     * When the pointer is inside the backpack area, the item snaps to grid cells
     * and is colored based on placement validity. Outside, it follows clicks.
     * The grab offset determines which cell of the item follows the cursor.
     *
     * @param g        Graphics2D context
     * @param bpView   backpack view for coordinate conversion
     * @param item     equipment being held
     * @param x        pointer x-coordinate
     * @param y        pointer y-coordinate
     * @param backpack backpack model for validity checking
     * @param state    item management state containing grab offset
     */
    public static void drawHeldItem(Graphics2D g, BackpackView bpView, Equipment item,
            int x, int y, Backpack backpack, ItemManagementState state) {
        Objects.requireNonNull(g, "g");
        Objects.requireNonNull(bpView, "bpView");
        Objects.requireNonNull(item, "item");
        Objects.requireNonNull(backpack, "backpack");
        Objects.requireNonNull(state, "state");

        var grabOffsetRow = state.getGrabOffsetRow();
        var grabOffsetCol = state.getGrabOffsetCol();

        var targetRow = -1;
        var targetCol = -1;
        var valid = false;

        try {
            var cursorRow = bpView.rowFromY(y);
            var cursorCol = bpView.columnFromX(x);
            // Calculate top-left position based on grab offset
            targetRow = cursorRow - grabOffsetRow;
            targetCol = cursorCol - grabOffsetCol;
            if (isValidGridPos(backpack, targetRow, targetCol)) {
                valid = backpack.canPlaceEquipment(item, targetRow, targetCol);
            } else {
                targetRow = -1;
                targetCol = -1;
            }
        } catch (IllegalArgumentException e) {
            // outside backpack -> free preview
        }

        var drawX = x - grabOffsetCol * bpView.cellSize();
        var drawY = y - grabOffsetRow * bpView.cellSize();
        // Snap to grid if inside backpack
        if (targetRow != -1 && targetCol != -1) {
            drawX = bpView.xFromColumn(targetCol);
            drawY = bpView.yFromRow(targetRow);
        }

        drawItemShape(g, bpView, item, drawX, drawY, valid);
    }

    /**
     * Attempts to pick up an item from the backpack at screen coordinates.
     * If found, removes from backpack and sets as held item with grab offset.
     * 
     * @param bpView   backpack view for coordinate conversion
     * @param backpack backpack model
     * @param x        screen x-coordinate
     * @param y        screen y-coordinate
     * @param state    item management state to update
     * @return the picked up Equipment, or null if nothing was picked up
     */
    public static Equipment tryPickUpFromBackpack(BackpackView bpView, Backpack backpack,
            int x, int y, ItemManagementState state) {
        Objects.requireNonNull(bpView, "bpView");
        Objects.requireNonNull(backpack, "backpack");
        Objects.requireNonNull(state, "state");
        try {
            var clickRow = bpView.rowFromY(y);
            var clickCol = bpView.columnFromX(x);
            var eq = backpack.equipmentAt(clickRow, clickCol);
            if (eq != null) {
                var topLeft = backpack.getPosition(eq);
                if (topLeft != null) {
                    var grabOffsetRow = clickRow - topLeft.row();
                    var grabOffsetCol = clickCol - topLeft.col();
                    state.setGrabOffset(grabOffsetRow, grabOffsetCol);
                } else {
                    state.setGrabOffset(0, 0);
                }
                state.setHeldItemFromExternal(false);
                backpack.removeEquipment(eq);
                return eq;
            }
        } catch (IllegalArgumentException e) {
            // outside backpack
        }
        return null;
    }

    /**
     * Attempts to pick up a floating item at screen coordinates.
     * Searches through floating items and picks up the first one hit.
     *
     * @param bpView backpack view for coordinate conversion
     * @param state  item management state containing floating items
     * @param x      screen x-coordinate
     * @param y      screen y-coordinate
     * @return the picked up Equipment, or null if nothing was picked up
     */
    public static Equipment tryPickUpFloating(BackpackView bpView, ItemManagementState state,
            int x, int y) {
        Objects.requireNonNull(bpView, "bpView");
        Objects.requireNonNull(state, "state");
        try {
            var clickRow = bpView.rowFromY(y);
            var clickCol = bpView.columnFromX(x);
            for (var i = 0; i < state.getFloatingItems().size(); i++) {
                var fi = state.getFloatingItems().get(i);
                if (fi.containsClick(clickRow, clickCol)) {
                    // Calculate grab offset based on click position relative to floating item's
                    // position
                    var grabOffsetRow = clickRow - fi.row();
                    var grabOffsetCol = clickCol - fi.col();
                    state.setGrabOffset(grabOffsetRow, grabOffsetCol);
                    state.setHeldItemFromExternal(false);
                    state.getFloatingItems().remove(i);
                    return fi.equipment();
                }
            }
        } catch (IllegalArgumentException e) {
            // outside backpack
        }
        return null;
    }

    /**
     * Rotates the currently held item by 90° clockwise.
     * Only rotates if the item allows rotation (curses cannot be rotated).
     * Updates the grab offset so rotation appears centered on the grabbed cell.
     *
     * @param state item management state containing the held item
     */
    public static void rotateHeldItem(ItemManagementState state) {
        Objects.requireNonNull(state, "state");
        var item = state.getHeldItem();
        if (item != null && item.item().canRotate()) {
            // Get the current shape height before rotation
            var oldHeight = item.getCurrentShape().height();
            var oldGrabRow = state.getGrabOffsetRow();
            var oldGrabCol = state.getGrabOffsetCol();

            // Rotate the item
            state.setHeldItem(item.rotate());

            // Transform grab offset for 90° clockwise rotation:
            // (row, col) -> (col, height - 1 - row)
            var newGrabRow = oldGrabCol;
            var newGrabCol = oldHeight - 1 - oldGrabRow;
            state.setGrabOffset(newGrabRow, newGrabCol);
        }
    }

    /**
     * Trashes (permanently deletes) the currently held item.
     * Curses cannot be trashed and will remain held.
     *
     * @param state item management state containing the held item
     */
    public static void trashHeldItem(ItemManagementState state) {
        Objects.requireNonNull(state, "state");
        var item = state.getHeldItem();
        if (item == null) {
            return;
        }
        // Impossible de jeter une curse
        switch (item.item()) {
            case Curse _ -> {
            }
            default -> state.clearHeldItem();
        }
    }

    /**
     * Draws a solid color background filling the entire screen.
     *
     * @param g       Graphics2D context
     * @param bgColor background color
     * @param width   screen width
     * @param height  screen height
     */
    public static void drawBackground(Graphics2D g, Color bgColor, int width, int height) {
        Objects.requireNonNull(g, "g");
        Objects.requireNonNull(bgColor, "bgColor");
        g.setColor(bgColor);
        g.fill(new Rectangle2D.Float(0, 0, width, height));
    }

    /**
     * Draws an image background scaled to fill the entire screen.
     *
     * @param g      Graphics2D context
     * @param image  background image to draw
     * @param width  screen width
     * @param height screen height
     */
    public static void drawBackground(Graphics2D g, java.awt.image.BufferedImage image, int width, int height) {
        Objects.requireNonNull(g, "g");
        Objects.requireNonNull(image, "image");
        g.drawImage(image, 0, 0, width, height, null);
    }

    /**
     * Draws an item shape preview at fixed cell size.
     * Used for displaying item shapes in shop/treasure displays.
     *
     * @param g        Graphics2D context
     * @param eq       equipment to preview
     * @param x        left x-coordinate
     * @param y        top y-coordinate
     * @param cellSize pixel size per cell
     */
    public static void drawItemPreview(Graphics2D g, Equipment eq, int x, int y, int cellSize) {
        Objects.requireNonNull(g, "g");
        Objects.requireNonNull(eq, "eq");
        drawShapeCells(g, eq, x, y, cellSize, BackpackView.colorFor(eq.item()));
    }

    /**
     * Handles common keyboard actions for item management (R to rotate, D to
     * trash).
     *
     * @param key   the pressed key
     * @param state item management state
     * @return true if a common action was handled
     */
    public static boolean handleCommonItemKeys(KeyboardEvent.Key key, ItemManagementState state) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(state, "state");
        if (key == KeyboardEvent.Key.R) {
            rotateHeldItem(state);
            return true;
        }
        if (key == KeyboardEvent.Key.D) {
            trashHeldItem(state);
            return true;
        }
        return false;
    }

}
