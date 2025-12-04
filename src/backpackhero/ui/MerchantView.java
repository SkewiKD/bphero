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

public class MerchantView {
    private static final Color BG_COLOR = new Color(70, 50, 30); // Brownish
    private static final int ITEM_PRICE = 10;

    private record FloatingItem(Equipment equipment, int row, int col) {
    }

    private static final class MerchantState {
        Equipment heldItem;
        boolean heldItemFromShop;
        int originalRow;
        int originalCol;

        int pointerX;
        int pointerY;
        final List<FloatingItem> floatingItems = new ArrayList<>();
    }

    public static Result merchantLoop(ApplicationContext context, Hero hero, Room room) {
        var screenInfo = context.getScreenInfo();
        int width = screenInfo.width();
        int height = screenInfo.height();
        List<Equipment> shopInventory = room.getShopInventory();

        // Initialize BackpackView at the bottom
        int bpHeight = (int) (Math.min(width, height) * 0.45);
        var tempView = BackpackView.initBackpackGraphics(0, 0, bpHeight, hero.backpack());
        int bpWidth = tempView.width();
        int bpX = (width - bpWidth) / 2;
        int bpY = height - bpHeight - 20;
        BackpackView bpView = BackpackView.initBackpackGraphics(bpX, bpY, bpHeight, hero.backpack());

        MerchantState state = new MerchantState();

        while (true) {
            renderMerchant(context, hero, shopInventory, state, bpView, width, height);
            Result res = handleInput(context, hero, shopInventory, state, bpView, width, height);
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

    private static Rectangle2D.Float getShopItemBounds(int startX, int startY, int index) {
        return new Rectangle2D.Float(startX + index * 150, startY, 120, 160);
    }

    private static Rectangle2D.Float getTrashButton(int width, int height) {
        return new Rectangle2D.Float(width - 120, height - 160, 100, 40);
    }

    private static Result handleInput(ApplicationContext context, Hero hero, List<Equipment> shopInventory,
            MerchantState state, BackpackView bpView, int width, int height) {
        var event = context.pollOrWaitEvent(10);
        if (event == null)
            return null;

        if (event instanceof KeyboardEvent ke && ke.action() == KeyboardEvent.Action.KEY_PRESSED) {
            if (ke.key() == KeyboardEvent.Key.Q) {
                cancelHeldItem(hero, shopInventory, state);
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
                return handleClick(hero, shopInventory, state, bpView, width, height, pe);
            }
        }
        return null;
    }

    private static Result handleClick(Hero hero, List<Equipment> shopInventory, MerchantState state,
            BackpackView bpView,
            int width, int height, PointerEvent pe) {
        int x = pe.location().x();
        int y = pe.location().y();

        // Buttons
        if (getLeaveButton(width, height).contains(x, y)) {
            cancelHeldItem(hero, shopInventory, state);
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

        // Shop Items Interaction
        int shopStartX = (width - (shopInventory.size() * 150)) / 2;
        int shopStartY = 100;

        // If holding nothing, try to buy or pick up
        if (state.heldItem == null) {
            // Try buy from shop
            for (int i = 0; i < shopInventory.size(); i++) {
                if (getShopItemBounds(shopStartX, shopStartY, i).contains(x, y)) {
                    if (hero.backpack().payGold(ITEM_PRICE)) {
                        state.heldItem = shopInventory.remove(i);
                        state.heldItemFromShop = true;
                    }
                    return null;
                }
            }

            // Try pick up from backpack
            if (tryPickUpFromBackpack(state, bpView, hero.backpack(), x, y)) {
                return null;
            }

            // Try pick up from floating
            if (tryPickUpFloating(state, bpView, x, y)) {
                return null;
            }

        } else {
            // If holding item, try to place
            // Check if dropped in shop area (Cancel action)
            if (y < bpView.yOrigin() - 20) {
                cancelHeldItem(hero, shopInventory, state);
                return null;
            }

            // Try place in backpack
            boolean dropped = tryDrop(bpView, hero.backpack(), state.heldItem, x, y, state.floatingItems);
            if (dropped) {
                state.heldItem = null;
            }
        }

        revalidateFloatingItems(hero.backpack(), state.floatingItems);
        return null;
    }

    private static void rotateHeldItem(MerchantState state) {
        if (state.heldItem != null && state.heldItem.item().canRotate()) {
            state.heldItem = state.heldItem.rotate();
        }
    }

    private static void trashHeldItem(MerchantState state) {
        if (state.heldItem != null) {
            // If it was from shop, maybe we should refund?
            // "Trash" usually implies destroying.
            // But if user accidentally trashes a just-bought item, they might be mad.
            // However, "D" for drop/trash.
            // Let's just destroy it. If they want refund, they should drop in shop area.
            state.heldItem = null;
        }
    }

    private static void cancelHeldItem(Hero hero, List<Equipment> shopInventory, MerchantState state) {
        if (state.heldItem == null)
            return;

        if (state.heldItemFromShop) {
            // Refund and return to shop
            hero.backpack().collectGold(ITEM_PRICE);
            shopInventory.add(state.heldItem);
        } else {
            // Return to original position
            if (hero.backpack().canPlaceEquipment(state.heldItem, state.originalRow, state.originalCol)) {
                hero.backpack().addEquipment(state.heldItem, state.originalRow, state.originalCol);
            } else {
                // If occupied, add to floating
                state.floatingItems.add(new FloatingItem(state.heldItem, state.originalRow, state.originalCol));
            }
        }
        state.heldItem = null;
    }

    // --- Backpack Logic ---

    private static boolean tryPickUpFromBackpack(MerchantState state, BackpackView bpView, Backpack backpack, int x,
            int y) {
        try {
            int row = bpView.rowFromY(y);
            int col = bpView.columnFromX(x);
            Equipment eq = backpack.equipmentAt(row, col);
            if (eq != null) {
                var pos = backpack.getPosition(eq); // Get top-left position
                state.originalRow = pos.row();
                state.originalCol = pos.col();
                state.heldItemFromShop = false;

                backpack.removeEquipment(eq);
                state.heldItem = eq;
                return true;
            }
        } catch (IllegalArgumentException e) {
        }
        return false;
    }

    private static boolean tryPickUpFloating(MerchantState state, BackpackView bpView, int x, int y) {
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
                        state.heldItemFromShop = false;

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

    private static void renderMerchant(ApplicationContext context, Hero hero, List<Equipment> shopInventory,
            MerchantState state, BackpackView bpView, int w, int h) {
        context.renderFrame(g -> {
            g.setColor(BG_COLOR);
            g.fill(new Rectangle2D.Float(0, 0, w, h));

            g.setColor(Color.WHITE);
            drawCenteredString(g, "THE MERCHANT", w / 2, 30);
            drawCenteredString(g, "Your Gold: " + hero.backpack().getGoldAmount(), w / 2, 50);
            drawCenteredString(g, "Drag items to buy (" + ITEM_PRICE + " Gold). 'D' to Trash.", w / 2, 70);

            // Draw Shop Items
            int shopStartX = (w - (shopInventory.size() * 150)) / 2;
            int shopStartY = 100;
            for (int i = 0; i < shopInventory.size(); i++) {
                drawShopItem(g, shopInventory.get(i), shopStartX, shopStartY, i);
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

    private static void drawShopItem(Graphics2D g, Equipment eq, int startX, int startY, int index) {
        var bounds = getShopItemBounds(startX, startY, index);
        g.setColor(Color.DARK_GRAY);
        g.fill(bounds);
        g.setColor(Color.WHITE);
        g.draw(bounds);

        g.drawString(ITEM_PRICE + " G", (int) bounds.x + 10, (int) bounds.y + 20);
        g.drawString(eq.item().getName(), (int) bounds.x + 10, (int) bounds.y + 40);

        // Preview
        drawItemPreview(g, eq, (int) bounds.x + 10, (int) bounds.y + 60);
    }

    private static void drawItemPreview(Graphics2D g, Equipment eq, int x, int y) {
        int cellSize = 20;
        var shape = eq.getCurrentShape();
        g.setColor(Color.BLACK);
        g.fillRect(x, y, 3 * cellSize, 3 * cellSize);
        g.setColor(BackpackView.colorFor(eq.item()));
        for (var pos : shape.getOccupiedPositions()) {
            g.fillRect(x + pos.col() * cellSize, y + pos.row() * cellSize, cellSize - 2, cellSize - 2);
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
