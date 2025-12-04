package backpackhero.ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.List;

import com.github.forax.zen.ApplicationContext;
import com.github.forax.zen.KeyboardEvent;
import com.github.forax.zen.PointerEvent;

import backpackhero.model.Backpack;
import backpackhero.model.Hero;
import backpackhero.model.Room;
import backpackhero.model.item.Equipment;

public class TreasureView {
    private static final Color BG_COLOR = new Color(100, 80, 20); // Gold/Brownish
    private static final int PREVIEW_CELL_SIZE = 30;

    private record FloatingItem(Equipment equipment, int row, int col) {
    }

    private static final class TreasureState {
        Equipment heldItem;
        boolean heldItemFromTreasure; // true if the held item came from the chest
        int originalRow; // if from backpack
        int originalCol; // if from backpack

        int pointerX;
        int pointerY;
        final List<FloatingItem> floatingItems = new ArrayList<>();
    }

    public static Result treasureLoop(ApplicationContext context, Hero hero, Room room) {
        var screenInfo = context.getScreenInfo();
        int width = screenInfo.width();
        int height = screenInfo.height();
        List<Equipment> treasure = room.getShopInventory();

        // Initialize BackpackView
        int bpHeight = (int) (Math.min(width, height) * 0.45);
        var tempView = BackpackView.initBackpackGraphics(0, 0, bpHeight, hero.backpack());
        int bpWidth = tempView.width();
        int bpX = (width - bpWidth) / 2;
        int bpY = height - bpHeight - 20;
        BackpackView bpView = BackpackView.initBackpackGraphics(bpX, bpY, bpHeight, hero.backpack());

        TreasureState state = new TreasureState();

        while (true) {
            renderTreasure(context, hero, treasure, state, bpView, width, height);
            Result res = handleInput(context, hero, treasure, state, bpView, width, height);
            if (res != null)
                return res;
        }
    }

    private static Rectangle2D.Float getLeaveButton(int width, int height) {
        return new Rectangle2D.Float(width - 120, height - 60, 100, 40);
    }

    private static Rectangle2D.Float getRotateButton(int width, int height) {
        return new Rectangle2D.Float(width - 120, height - 110, 100, 40);
    }

    private static Rectangle2D.Float getTrashButton(int width, int height) {
        return new Rectangle2D.Float(width - 120, height - 160, 100, 40);
    }

    private static Rectangle2D.Float getTreasureItemBounds(int width, int height) {
        return new Rectangle2D.Float(width / 2 - 60, 100, 120, 120);
    }

    private static Result handleInput(ApplicationContext context, Hero hero, List<Equipment> treasure,
            TreasureState state, BackpackView bpView, int width, int height) {
        var event = context.pollOrWaitEvent(10);
        if (event == null)
            return null;

        if (event instanceof KeyboardEvent ke && ke.action() == KeyboardEvent.Action.KEY_PRESSED) {
            if (ke.key() == KeyboardEvent.Key.Q) {
                cancelHeldItem(hero, treasure, state);
                return Result.QUIT;
            }
            if (ke.key() == KeyboardEvent.Key.R) {
                rotateHeldItem(state);
            }
            if (ke.key() == KeyboardEvent.Key.D) {
                trashHeldItem(state);
            }
        }

        if (event instanceof PointerEvent pe) {
            state.pointerX = pe.location().x();
            state.pointerY = pe.location().y();

            if (pe.action() == PointerEvent.Action.POINTER_DOWN) {
                return handleClick(hero, treasure, state, bpView, width, height, pe);
            }
        }
        return null;
    }

    private static Result handleClick(Hero hero, List<Equipment> treasure, TreasureState state,
            BackpackView bpView, int width, int height, PointerEvent pe) {
        int x = pe.location().x();
        int y = pe.location().y();

        // Buttons
        if (getLeaveButton(width, height).contains(x, y)) {
            cancelHeldItem(hero, treasure, state);
            return Result.CONTINUE;
        }

        if (getRotateButton(width, height).contains(x, y)) {
            rotateHeldItem(state);
            return null;
        }

        if (getTrashButton(width, height).contains(x, y)) {
            trashHeldItem(state);
            return null;
        }

        // Interaction with Treasure Item
        if (state.heldItem == null && !treasure.isEmpty()) {
            if (getTreasureItemBounds(width, height).contains(x, y)) {
                state.heldItem = treasure.remove(0);
                state.heldItemFromTreasure = true;
                return null;
            }
        }

        // Interaction with Backpack
        if (state.heldItem == null) {
            // Pick up from backpack
            if (tryPickUpFromBackpack(state, bpView, hero.backpack(), x, y)) {
                return null;
            }
            // Pick up from floating
            if (tryPickUpFloating(state, bpView, x, y)) {
                return null;
            }
        } else {
            // Drop into backpack
            boolean dropped = tryDrop(bpView, hero.backpack(), state.heldItem, x, y, state.floatingItems);
            if (dropped) {
                state.heldItem = null;
            } else {
                // If clicked outside backpack...
                // If clicked in treasure area, return to treasure?
                if (getTreasureItemBounds(width, height).contains(x, y) && state.heldItemFromTreasure
                        && treasure.isEmpty()) {
                    treasure.add(state.heldItem);
                    state.heldItem = null;
                }
            }
        }

        revalidateFloatingItems(hero.backpack(), state.floatingItems);
        return null;
    }

    private static void rotateHeldItem(TreasureState state) {
        if (state.heldItem != null && state.heldItem.item().canRotate()) {
            state.heldItem = state.heldItem.rotate();
        }
    }

    private static void trashHeldItem(TreasureState state) {
        if (state.heldItem != null) {
            // Poof! It's gone.
            state.heldItem = null;
        }
    }

    private static void cancelHeldItem(Hero hero, List<Equipment> treasure, TreasureState state) {
        if (state.heldItem == null)
            return;

        if (state.heldItemFromTreasure) {
            // Return to treasure chest
            treasure.add(0, state.heldItem);
        } else {
            // Return to backpack
            if (hero.backpack().canPlaceEquipment(state.heldItem, state.originalRow, state.originalCol)) {
                hero.backpack().addEquipment(state.heldItem, state.originalRow, state.originalCol);
            } else {
                state.floatingItems.add(new FloatingItem(state.heldItem, state.originalRow, state.originalCol));
            }
        }
        state.heldItem = null;
    }

    // --- Backpack Logic (Duplicated from MerchantView/InventoryView for now) ---

    private static boolean tryPickUpFromBackpack(TreasureState state, BackpackView bpView, Backpack backpack, int x,
            int y) {
        try {
            int row = bpView.rowFromY(y);
            int col = bpView.columnFromX(x);
            Equipment eq = backpack.equipmentAt(row, col);
            if (eq != null) {
                var pos = backpack.getPosition(eq);
                state.originalRow = pos.row();
                state.originalCol = pos.col();
                state.heldItemFromTreasure = false;

                backpack.removeEquipment(eq);
                state.heldItem = eq;
                return true;
            }
        } catch (IllegalArgumentException e) {
        }
        return false;
    }

    private static boolean tryPickUpFloating(TreasureState state, BackpackView bpView, int x, int y) {
        try {
            int row = bpView.rowFromY(y);
            int col = bpView.columnFromX(x);
            for (int i = 0; i < state.floatingItems.size(); i++) {
                FloatingItem fi = state.floatingItems.get(i);
                var shape = fi.equipment().getCurrentShape();
                for (var pos : shape.getOccupiedPositions()) {
                    if (fi.row() + pos.row() == row && fi.col() + pos.col() == col) {
                        state.originalRow = fi.row();
                        state.originalCol = fi.col();
                        state.heldItemFromTreasure = false;

                        state.floatingItems.remove(i);
                        state.heldItem = fi.equipment();
                        return true;
                    }
                }
            }
        } catch (IllegalArgumentException e) {
        }
        return false;
    }

    private static boolean tryDrop(BackpackView bpView, Backpack backpack, Equipment item, int x, int y,
            List<FloatingItem> floatingItems) {
        try {
            int row = bpView.rowFromY(y);
            int col = bpView.columnFromX(x);

            if (backpack.canPlaceEquipment(item, row, col)) {
                backpack.addEquipment(item, row, col);
                return true;
            }
            // If valid grid but occupied, add to floating
            if (row >= 0 && row < backpack.maxRows() && col >= 0 && col < backpack.maxCols()) {
                floatingItems.add(new FloatingItem(item, row, col));
                return true;
            }
        } catch (IllegalArgumentException e) {
        }
        return false;
    }

    private static void revalidateFloatingItems(Backpack backpack, List<FloatingItem> floatingItems) {
        for (int i = floatingItems.size() - 1; i >= 0; i--) {
            FloatingItem fi = floatingItems.get(i);
            if (backpack.canPlaceEquipment(fi.equipment(), fi.row(), fi.col())) {
                backpack.addEquipment(fi.equipment(), fi.row(), fi.col());
                floatingItems.remove(i);
            }
        }
    }

    // --- Rendering ---

    private static void renderTreasure(ApplicationContext context, Hero hero, List<Equipment> treasure,
            TreasureState state, BackpackView bpView, int w, int h) {
        context.renderFrame(g -> {
            g.setColor(BG_COLOR);
            g.fill(new Rectangle2D.Float(0, 0, w, h));

            g.setColor(Color.WHITE);
            drawCenteredString(g, "TREASURE ROOM", w / 2, 30);
            drawCenteredString(g, "Drag items to organize. 'D' or Trash to delete.", w / 2, 50);

            // Draw Treasure Item Area
            var treasureBounds = getTreasureItemBounds(w, h);
            g.setColor(new Color(0, 0, 0, 100));
            g.fill(treasureBounds);
            g.setColor(Color.WHITE);
            g.draw(treasureBounds);
            drawCenteredString(g, "CHEST", (int) treasureBounds.getCenterX(), (int) treasureBounds.y - 10);

            if (!treasure.isEmpty()) {
                Equipment item = treasure.get(0);
                // Draw Item Preview in chest
                drawItemPreview(g, item, (int) treasureBounds.x + 10, (int) treasureBounds.y + 10);
                drawCenteredString(g, item.item().getName(), (int) treasureBounds.getCenterX(),
                        (int) treasureBounds.getMaxY() + 15);
            } else {
                drawCenteredString(g, "Empty", (int) treasureBounds.getCenterX(), (int) treasureBounds.getCenterY());
            }

            // Draw Backpack
            bpView.draw(g, hero.backpack());

            // Draw Floating Items
            for (FloatingItem fi : state.floatingItems) {
                drawFloatingItem(g, bpView, fi);
            }

            // Draw Buttons
            drawButton(g, getLeaveButton(w, h), "Leave");
            drawButton(g, getRotateButton(w, h), "Rotate (R)");
            drawButton(g, getTrashButton(w, h), "Trash (D)");

            // Draw Held Item
            if (state.heldItem != null) {
                drawHeldItem(g, bpView, state.heldItem, state.pointerX, state.pointerY, hero.backpack());
            }
        });
    }

    private static void drawItemPreview(Graphics2D g, Equipment eq, int x, int y) {
        var shape = eq.getCurrentShape();
        g.setColor(BackpackView.colorFor(eq.item()));
        for (var pos : shape.getOccupiedPositions()) {
            g.fillRect(x + pos.col() * PREVIEW_CELL_SIZE, y + pos.row() * PREVIEW_CELL_SIZE, PREVIEW_CELL_SIZE - 2,
                    PREVIEW_CELL_SIZE - 2);
            g.setColor(Color.WHITE);
            g.drawRect(x + pos.col() * PREVIEW_CELL_SIZE, y + pos.row() * PREVIEW_CELL_SIZE, PREVIEW_CELL_SIZE - 2,
                    PREVIEW_CELL_SIZE - 2);
        }
    }

    private static void drawFloatingItem(Graphics2D g, BackpackView bpView, FloatingItem fi) {
        int drawX = bpView.xFromColumn(fi.col());
        int drawY = bpView.yFromRow(fi.row());
        int cellSize = bpView.cellSize();
        var occupied = fi.equipment().getCurrentShape().getOccupiedPositions();
        Color baseColor = new Color(255, 0, 0, 150);

        for (var rel : occupied) {
            int cellX = drawX + rel.col() * cellSize;
            int cellY = drawY + rel.row() * cellSize;
            g.setColor(baseColor);
            g.fillRect(cellX, cellY, cellSize - 2, cellSize - 2);
            g.setColor(Color.WHITE);
            g.drawRect(cellX, cellY, cellSize - 2, cellSize - 2);
        }
    }

    private static void drawHeldItem(Graphics2D g, BackpackView bpView, Equipment item, int x, int y,
            Backpack backpack) {
        int row = -1;
        int col = -1;
        boolean valid = false;

        try {
            row = bpView.rowFromY(y);
            col = bpView.columnFromX(x);
            if (row >= 0 && row < backpack.maxRows() && col >= 0 && col < backpack.maxCols()) {
                valid = backpack.canPlaceEquipment(item, row, col);
            }
        } catch (IllegalArgumentException e) {
        }

        int drawX = x;
        int drawY = y;
        if (row != -1 && col != -1) {
            drawX = bpView.xFromColumn(col);
            drawY = bpView.yFromRow(row);
        }

        var occupied = item.getCurrentShape().getOccupiedPositions();
        int cellSize = bpView.cellSize();
        Color baseColor = valid ? BackpackView.colorFor(item.item()) : new Color(255, 0, 0, 150);

        for (var rel : occupied) {
            int cellX = drawX + rel.col() * cellSize;
            int cellY = drawY + rel.row() * cellSize;
            g.setColor(baseColor);
            g.fillRect(cellX, cellY, cellSize - 2, cellSize - 2);
            g.setColor(Color.WHITE);
            g.drawRect(cellX, cellY, cellSize - 2, cellSize - 2);
        }
    }

    private static void drawButton(Graphics2D g, Rectangle2D.Float btn, String text) {
        g.setColor(Color.LIGHT_GRAY);
        g.fill(btn);
        g.setColor(Color.BLACK);
        g.draw(btn);
        int textW = g.getFontMetrics().stringWidth(text);
        g.drawString(text, btn.x + (btn.width - textW) / 2, btn.y + 25);
    }

    private static void drawCenteredString(Graphics2D g, String text, int x, int y) {
        int width = g.getFontMetrics().stringWidth(text);
        g.drawString(text, x - width / 2, y);
    }
}
