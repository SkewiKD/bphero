package backpackhero.ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.util.List;

import backpackhero.model.Backpack;
import backpackhero.model.item.Equipment;
import backpackhero.model.item.Curse;

/**
 * Shared UI utilities for backpack item management.
 */
public final class ViewUtils {

    private ViewUtils() {
    }

    /**
     * Validates if a grid position is within bounds.
     */
    public static boolean isValidGridPos(Backpack bp, int row, int col) {
        return row >= 0 && row < bp.maxRows() && col >= 0 && col < bp.maxCols();
    }

    /**
     * Attempts to drop an item at the specified position.
     */
    public static boolean tryDrop(BackpackView bpView, Backpack bp, Equipment item,
            int x, int y, List<FloatingItem> floatingItems) {
        try {
            int row = bpView.rowFromY(y);
            int col = bpView.columnFromX(x);
            if (bp.canPlaceEquipment(item, row, col)) {
                bp.addEquipment(item, row, col);
                return true;
            }
            if (isValidGridPos(bp, row, col)) {
                floatingItems.add(new FloatingItem(item, row, col));
                return true;
            }
        } catch (IllegalArgumentException e) {
            // outside backpack area
        }
        return false;
    }

    /**
     * Revalidates floating items and places them if possible.
     */
    public static void revalidateFloatingItems(Backpack bp, List<FloatingItem> items) {
        for (int i = items.size() - 1; i >= 0; i--) {
            FloatingItem fi = items.get(i);
            if (bp.canPlaceEquipment(fi.equipment(), fi.row(), fi.col())) {
                bp.addEquipment(fi.equipment(), fi.row(), fi.col());
                items.remove(i);
            }
        }
    }

    /**
     * Draws a standard button.
     */
    public static void drawButton(Graphics2D g, Rectangle2D.Float btn, String text) {
        g.setColor(Color.LIGHT_GRAY);
        g.fill(btn);
        g.setColor(Color.BLACK);
        g.draw(btn);
        int textW = g.getFontMetrics().stringWidth(text);
        g.drawString(text, btn.x + (btn.width - textW) / 2, btn.y + 25);
    }

    // ---------------------------------------------------------------------------
    // Common button positions
    // ---------------------------------------------------------------------------

    /**
     * Returns the standard "Leave" or "Close" button position (bottom-right).
     */
    public static Rectangle2D.Float getLeaveButton(int width, int height) {
        return new Rectangle2D.Float(width - 120, height - 60, 100, 40);
    }

    /**
     * Returns the standard "Trash" button position (above Leave button).
     */
    public static Rectangle2D.Float getTrashButton(int width, int height) {
        return new Rectangle2D.Float(width - 120, height - 110, 100, 40);
    }

    /**
     * Draws a centered string.
     */
    public static void drawCenteredString(Graphics2D g, String text, int x, int y) {
        int width = g.getFontMetrics().stringWidth(text);
        g.drawString(text, x - width / 2, y);
    }

    /**
     * Draws an item shape at the specified position.
     */
    public static void drawItemShape(Graphics2D g, BackpackView bpView, Equipment item,
            int x, int y, boolean valid) {
        var occupied = item.getCurrentShape().getOccupiedPositions();
        int cellSize = bpView.cellSize();
        Color baseColor = valid ? BackpackView.colorFor(item.item()) : new Color(255, 0, 0, 150);
        for (var rel : occupied) {
            int cellX = x + rel.col() * cellSize;
            int cellY = y + rel.row() * cellSize;
            g.setColor(baseColor);
            g.fillRect(cellX, cellY, cellSize, cellSize);
            g.setColor(Color.WHITE);
            g.drawRect(cellX, cellY, cellSize, cellSize);
        }
    }

    /**
     * Draws a floating item.
     */
    public static void drawFloatingItem(Graphics2D g, BackpackView bpView, FloatingItem fi) {
        int drawX = bpView.xFromColumn(fi.col());
        int drawY = bpView.yFromRow(fi.row());
        drawItemShape(g, bpView, fi.equipment(), drawX, drawY, false);
    }

    /**
     * Creates a centered BackpackView.
     */
    public static BackpackView createCenteredBackpackView(int width, int height, Backpack bp, double scale,
            int bottomMargin) {
        int bpHeight = (int) (Math.min(width, height) * scale);
        var tempView = BackpackView.initBackpackGraphics(0, 0, bpHeight, bp);
        int bpWidth = tempView.width();
        int bpX = (width - bpWidth) / 2;
        int bpY = height - bpHeight - bottomMargin;
        return BackpackView.initBackpackGraphics(bpX, bpY, bpHeight, bp);
    }

    /**
     * Draws a held item with snapping to grid when inside backpack.
     */
    public static void drawHeldItem(Graphics2D g, BackpackView bpView, Equipment item,
            int x, int y, Backpack backpack) {
        int row = -1;
        int col = -1;
        boolean valid = false;

        try {
            row = bpView.rowFromY(y);
            col = bpView.columnFromX(x);
            if (isValidGridPos(backpack, row, col)) {
                valid = backpack.canPlaceEquipment(item, row, col);
            } else {
                row = -1;
                col = -1;
            }
        } catch (IllegalArgumentException e) {
            // outside backpack -> free preview
        }

        int drawX = x;
        int drawY = y;
        // Snap to grid if inside backpack
        if (row != -1 && col != -1) {
            drawX = bpView.xFromColumn(col);
            drawY = bpView.yFromRow(row);
        }

        drawItemShape(g, bpView, item, drawX, drawY, valid);
    }

    /**
     * Tries to pick up an item from the backpack at the given coordinates.
     * 
     * @return the picked up equipment, or null if nothing was picked up
     */
    public static Equipment tryPickUpFromBackpack(BackpackView bpView, Backpack backpack,
            int x, int y, ItemManagementState state) {
        try {
            int row = bpView.rowFromY(y);
            int col = bpView.columnFromX(x);
            Equipment eq = backpack.equipmentAt(row, col);
            if (eq != null) {
                var pos = backpack.getPosition(eq);
                state.setOriginalPosition(pos.row(), pos.col());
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
     * Tries to pick up a floating item at the given coordinates.
     * 
     * @return the picked up equipment, or null if nothing was picked up
     */
    public static Equipment tryPickUpFloating(BackpackView bpView, ItemManagementState state,
            int x, int y) {
        try {
            int row = bpView.rowFromY(y);
            int col = bpView.columnFromX(x);
            for (int i = 0; i < state.getFloatingItems().size(); i++) {
                FloatingItem fi = state.getFloatingItems().get(i);
                if (fi.containsClick(row, col)) {
                    state.setOriginalPosition(fi.row(), fi.col());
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
     * Rotates the held item if rotation is allowed.
     */
    public static void rotateHeldItem(ItemManagementState state) {
        if (state.getHeldItem() != null && state.getHeldItem().item().canRotate()) {
            state.setHeldItem(state.getHeldItem().rotate());
        }
    }

    /**
     * Trashes (deletes) the held item. Cannot trash curses.
     */
    public static void trashHeldItem(ItemManagementState state) {
        if (state.getHeldItem() == null) {
            return;
        }
        // Impossible de jeter une curse
        switch (state.getHeldItem().item()) {
            case Curse _ -> {
            }
            default -> state.clearHeldItem();
        }
    }

    // ---------------------------------------------------------------------------
    // Background and Preview Drawing
    // ---------------------------------------------------------------------------

    /**
     * Draws a full-screen background with the specified color.
     */
    public static void drawBackground(Graphics2D g, Color bgColor, int width, int height) {
        g.setColor(bgColor);
        g.fill(new Rectangle2D.Float(0, 0, width, height));
    }

    /**
     * Draws an item preview with the specified cell size.
     */
    public static void drawItemPreview(Graphics2D g, Equipment eq, int x, int y, int cellSize) {
        var shape = eq.getCurrentShape();
        g.setColor(BackpackView.colorFor(eq.item()));
        for (var pos : shape.getOccupiedPositions()) {
            int cellX = x + pos.col() * cellSize;
            int cellY = y + pos.row() * cellSize;
            g.fillRect(cellX, cellY, cellSize, cellSize);
            g.setColor(Color.WHITE);
            g.drawRect(cellX, cellY, cellSize, cellSize);
            g.setColor(BackpackView.colorFor(eq.item()));
        }
    }

    /**
     * Draws an item preview with black background (for merchant shop items).
     */
    public static void drawItemPreviewWithBackground(Graphics2D g, Equipment eq, int x, int y, int cellSize) {
        g.setColor(Color.BLACK);
        g.fillRect(x, y, 3 * cellSize, 3 * cellSize);
        g.setColor(BackpackView.colorFor(eq.item()));
        for (var pos : eq.getCurrentShape().getOccupiedPositions()) {
            g.fillRect(x + pos.col() * cellSize, y + pos.row() * cellSize,
                    cellSize - 2, cellSize - 2);
        }
    }

    // ---------------------------------------------------------------------------
    // Held Item Cancellation
    // ---------------------------------------------------------------------------

    /**
     * Cancels the held item - returns it to backpack or as floating item.
     * For items from the backpack (not external).
     */
    public static void cancelHeldItemToBackpack(Backpack backpack, ItemManagementState state) {
        if (state.getHeldItem() == null)
            return;

        if (backpack.canPlaceEquipment(state.getHeldItem(),
                state.getOriginalRow(), state.getOriginalCol())) {
            backpack.addEquipment(state.getHeldItem(),
                    state.getOriginalRow(), state.getOriginalCol());
        } else {
            state.getFloatingItems().add(
                    new FloatingItem(state.getHeldItem(), state.getOriginalRow(), state.getOriginalCol()));
        }
        state.clearHeldItem();
    }
}
