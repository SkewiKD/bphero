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
    private static final Color BG_COLOR = new Color(70, 50, 30); // brownish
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
        // main loop for the merchant interface
        var screenInfo = context.getScreenInfo();
        BackpackView bpView = createBackpackView(screenInfo.width(), screenInfo.height(), hero);
        MerchantState state = new MerchantState();
        List<Equipment> shopInventory = room.getShopInventory();

        while (true) {
            renderMerchant(context, hero, shopInventory, state, bpView, screenInfo.width(), screenInfo.height());
            Result res = handleInput(context, hero, shopInventory, state, bpView, screenInfo.width(),
                    screenInfo.height());
            if (res != null)
                return res;
        }
    }

    private static BackpackView createBackpackView(int width, int height, Hero hero) {
        int bpHeight = (int) (Math.min(width, height) * 0.45);
        var tempView = BackpackView.initBackpackGraphics(0, 0, bpHeight, hero.backpack());
        int bpWidth = tempView.width();
        int bpX = (width - bpWidth) / 2;
        int bpY = height - bpHeight - 20;
        return BackpackView.initBackpackGraphics(bpX, bpY, bpHeight, hero.backpack());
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

        if (event instanceof KeyboardEvent ke) {
            return handleKeyboard(ke, hero, shopInventory, state);
        }
        if (event instanceof PointerEvent pe) {
            return handlePointer(hero, shopInventory, state, bpView, width, height, pe);
        }
        return null;
    }

    private static Result handlePointer(Hero hero, List<Equipment> shopInventory, MerchantState state,
            BackpackView bpView, int width, int height, PointerEvent pe) {
        state.pointerX = pe.location().x();
        state.pointerY = pe.location().y();
        if (pe.action() == PointerEvent.Action.POINTER_DOWN) {
            return handleClick(hero, shopInventory, state, bpView, width, height, pe);
        }
        return null;
    }

    private static Result handleKeyboard(KeyboardEvent ke, Hero hero, List<Equipment> shopInventory,
            MerchantState state) {
        if (ke.action() != KeyboardEvent.Action.KEY_PRESSED)
            return null;
        if (ke.key() == KeyboardEvent.Key.Q) {
            cancelHeldItem(hero, shopInventory, state);
            return Result.QUIT;
        }
        if (ke.key() == KeyboardEvent.Key.R)
            rotateHeldItem(state);
        if (ke.key() == KeyboardEvent.Key.D)
            trashHeldItem(state);
        return null;
    }

    private static Result handleClick(Hero hero, List<Equipment> shopInventory, MerchantState state,
            BackpackView bpView,
            int width, int height, PointerEvent pe) {
        int x = pe.location().x();
        int y = pe.location().y();

        Result btnRes = handleButtons(hero, shopInventory, state, width, height, x, y);
        if (btnRes != null || getRotateButton(width, height).contains(x, y)
                || getTrashButton(width, height).contains(x, y))
            return btnRes;

        return handleShopInteraction(hero, shopInventory, state, bpView, width, height, x, y);
    }

    private static Result handleButtons(Hero hero, List<Equipment> shopInventory, MerchantState state, int w, int h,
            int x, int y) {
        // handles button clicks (leave, rotate, trash)
        if (getLeaveButton(w, h).contains(x, y)) {
            cancelHeldItem(hero, shopInventory, state);
            return Result.CONTINUE;
        }
        if (getRotateButton(w, h).contains(x, y))
            rotateHeldItem(state);
        if (getTrashButton(w, h).contains(x, y))
            trashHeldItem(state);
        return null;
    }

    private static Result handleShopInteraction(Hero hero, List<Equipment> shopInventory, MerchantState state,
            BackpackView bpView, int w, int h, int x, int y) {
        // handles buying or interacting with items
        if (state.heldItem == null) {
            return tryPickUpOrBuy(hero, shopInventory, state, bpView, w, x, y);
        } else {
            return tryPlaceOrCancel(hero, shopInventory, state, bpView, x, y);
        }
    }

    private static Result tryPickUpOrBuy(Hero hero, List<Equipment> shopInventory, MerchantState state,
            BackpackView bpView, int w, int x, int y) {
        // attempts to buy from shop or pick up from backpack
        if (tryBuyFromShop(hero, shopInventory, state, w, x, y))
            return null;
        if (tryPickUpFromBackpack(state, bpView, hero.backpack(), x, y))
            return null;
        if (tryPickUpFloating(state, bpView, x, y))
            return null;
        return null;
    }

    private static boolean tryBuyFromShop(Hero hero, List<Equipment> shopInventory, MerchantState state, int w, int x,
            int y) {
        // checks if click is on a shop item and buys it if affordable
        int shopStartX = (w - (shopInventory.size() * 150)) / 2;
        int shopStartY = 100;
        for (int i = 0; i < shopInventory.size(); i++) {
            if (getShopItemBounds(shopStartX, shopStartY, i).contains(x, y)) {
                if (hero.backpack().payGold(ITEM_PRICE)) {
                    state.heldItem = shopInventory.remove(i);
                    state.heldItemFromShop = true;
                }
                return true;
            }
        }
        return false;
    }

    private static Result tryPlaceOrCancel(Hero hero, List<Equipment> shopInventory, MerchantState state,
            BackpackView bpView, int x, int y) {
        // attempts to place held item or cancel transaction
        if (y < bpView.yOrigin() - 20) {
            cancelHeldItem(hero, shopInventory, state);
            return null;
        }
        boolean dropped = tryDrop(bpView, hero.backpack(), state.heldItem, x, y, state.floatingItems);
        if (dropped) {
            state.heldItem = null;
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
            state.heldItem = null;
        }
    }

    private static void cancelHeldItem(Hero hero, List<Equipment> shopInventory, MerchantState state) {
        // returns item to shop (refund) or backpack
        if (state.heldItem == null)
            return;

        if (state.heldItemFromShop) {
            hero.backpack().collectGold(ITEM_PRICE);
            shopInventory.add(state.heldItem);
        } else {
            returnToOriginalPos(hero, state);
        }
        state.heldItem = null;
    }

    private static void returnToOriginalPos(Hero hero, MerchantState state) {
        if (hero.backpack().canPlaceEquipment(state.heldItem, state.originalRow, state.originalCol)) {
            hero.backpack().addEquipment(state.heldItem, state.originalRow, state.originalCol);
        } else {
            state.floatingItems.add(new FloatingItem(state.heldItem, state.originalRow, state.originalCol));
        }
    }

    // --- backpack logic ---

    private static boolean tryPickUpFromBackpack(MerchantState state, BackpackView bpView, Backpack backpack, int x,
            int y) {
        try {
            int row = bpView.rowFromY(y);
            int col = bpView.columnFromX(x);
            Equipment eq = backpack.equipmentAt(row, col);
            if (eq != null) {
                setHeldItemFromBackpack(state, backpack, eq);
                return true;
            }
        } catch (IllegalArgumentException e) {
        }
        return false;
    }

    private static void setHeldItemFromBackpack(MerchantState state, Backpack backpack, Equipment eq) {
        var pos = backpack.getPosition(eq);
        state.originalRow = pos.row();
        state.originalCol = pos.col();
        state.heldItemFromShop = false;
        backpack.removeEquipment(eq);
        state.heldItem = eq;
    }

    private static boolean tryPickUpFloating(MerchantState state, BackpackView bpView, int x, int y) {
        try {
            int row = bpView.rowFromY(y);
            int col = bpView.columnFromX(x);
            return checkFloatingItems(state, row, col);
        } catch (IllegalArgumentException e) {
        }
        return false;
    }

    private static boolean checkFloatingItems(MerchantState state, int row, int col) {
        for (int i = 0; i < state.floatingItems.size(); i++) {
            FloatingItem fi = state.floatingItems.get(i);
            if (isClickOnFloatingItem(fi, row, col)) {
                pickUpFloatingItem(state, i, fi);
                return true;
            }
        }
        return false;
    }

    private static void pickUpFloatingItem(MerchantState state, int index, FloatingItem fi) {
        state.originalRow = fi.row();
        state.originalCol = fi.col();
        state.heldItemFromShop = false;
        state.floatingItems.remove(index);
        state.heldItem = fi.equipment();
    }

    private static boolean isClickOnFloatingItem(FloatingItem fi, int row, int col) {
        var shape = fi.equipment().getCurrentShape();
        for (var pos : shape.getOccupiedPositions()) {
            if (fi.row() + pos.row() == row && fi.col() + pos.col() == col) {
                return true;
            }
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
            if (isValidGridPos(backpack, row, col)) {
                floatingItems.add(new FloatingItem(item, row, col));
                return true;
            }
        } catch (IllegalArgumentException e) {
        }
        return false;
    }

    private static boolean isValidGridPos(Backpack backpack, int row, int col) {
        return row >= 0 && row < backpack.maxRows() && col >= 0 && col < backpack.maxCols();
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

    // --- rendering ---

    private static void renderMerchant(ApplicationContext context, Hero hero, List<Equipment> shopInventory,
            MerchantState state, BackpackView bpView, int w, int h) {
        context.renderFrame(g -> {
            drawBackground(g, w, h);
            drawText(g, hero, w);
            drawShopItems(g, shopInventory, w);
            bpView.draw(g, hero.backpack());
            drawFloatingItems(g, bpView, state.floatingItems);
            drawButtons(g, w, h);
            if (state.heldItem != null) {
                drawHeldItem(g, bpView, state.heldItem, state.pointerX, state.pointerY, hero.backpack());
            }
        });
    }

    private static void drawBackground(Graphics2D g, int w, int h) {
        g.setColor(BG_COLOR);
        g.fill(new Rectangle2D.Float(0, 0, w, h));
    }

    private static void drawText(Graphics2D g, Hero hero, int w) {
        g.setColor(Color.WHITE);
        drawCenteredString(g, "THE MERCHANT", w / 2, 30);
        drawCenteredString(g, "Your Gold: " + hero.backpack().getGoldAmount(), w / 2, 50);
        drawCenteredString(g, "Drag items to buy (" + ITEM_PRICE + " Gold). 'D' to Trash.", w / 2, 70);
    }

    private static void drawShopItems(Graphics2D g, List<Equipment> shopInventory, int w) {
        int shopStartX = (w - (shopInventory.size() * 150)) / 2;
        int shopStartY = 100;
        for (int i = 0; i < shopInventory.size(); i++) {
            drawShopItem(g, shopInventory.get(i), shopStartX, shopStartY, i);
        }
    }

    private static void drawFloatingItems(Graphics2D g, BackpackView bpView, List<FloatingItem> items) {
        for (FloatingItem fi : items) {
            drawFloatingItem(g, bpView, fi);
        }
    }

    private static void drawButtons(Graphics2D g, int w, int h) {
        drawButton(g, getLeaveButton(w, h), "Leave");
        drawButton(g, getRotateButton(w, h), "Rotate (R)");
        drawButton(g, getTrashButton(w, h), "Trash (D)");
    }

    private static void drawShopItem(Graphics2D g, Equipment eq, int startX, int startY, int index) {
        var bounds = getShopItemBounds(startX, startY, index);
        g.setColor(Color.DARK_GRAY);
        g.fill(bounds);
        g.setColor(Color.WHITE);
        g.draw(bounds);

        g.drawString(ITEM_PRICE + " G", (int) bounds.x + 10, (int) bounds.y + 20);
        g.drawString(eq.item().getName(), (int) bounds.x + 10, (int) bounds.y + 40);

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
        drawItemShape(g, bpView, fi.equipment(), drawX, drawY, false);
    }

    private static void drawHeldItem(Graphics2D g, BackpackView bpView, Equipment item, int x, int y,
            Backpack backpack) {
        boolean valid = isValidDrop(bpView, backpack, item, x, y);
        int drawX = x;
        int drawY = y;
        if (valid) {
            int row = bpView.rowFromY(y);
            int col = bpView.columnFromX(x);
            drawX = bpView.xFromColumn(col);
            drawY = bpView.yFromRow(row);
        }

        drawItemShape(g, bpView, item, drawX, drawY, valid);
    }

    private static boolean isValidDrop(BackpackView bpView, Backpack backpack, Equipment item, int x, int y) {
        try {
            int row = bpView.rowFromY(y);
            int col = bpView.columnFromX(x);
            return isValidGridPos(backpack, row, col) && backpack.canPlaceEquipment(item, row, col);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static void drawItemShape(Graphics2D g, BackpackView bpView, Equipment item, int x, int y, boolean valid) {
        var occupied = item.getCurrentShape().getOccupiedPositions();
        int cellSize = bpView.cellSize();
        Color baseColor = valid ? BackpackView.colorFor(item.item()) : new Color(255, 0, 0, 150);

        for (var rel : occupied) {
            int cellX = x + rel.col() * cellSize;
            int cellY = y + rel.row() * cellSize;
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
