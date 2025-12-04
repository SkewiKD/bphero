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
        BackpackView bpView = ViewUtils.createCenteredBackpackView(
                screenInfo.width(), screenInfo.height(), hero.backpack(), 0.45, 20);

        MerchantState state = new MerchantState();
        List<Equipment> shopInventory = room.getShopInventory();

        while (true) {
            renderMerchant(context, hero, shopInventory, state, bpView,
                    screenInfo.width(), screenInfo.height());
            Result res = handleInput(context, hero, shopInventory, state, bpView,
                    screenInfo.width(), screenInfo.height());
            if (res != null) {
                return res;
            }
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

    // ---------------------------------------------------------------------------
    // Input
    // ---------------------------------------------------------------------------

    private static Result handleInput(ApplicationContext context, Hero hero,
            List<Equipment> shopInventory,
            MerchantState state, BackpackView bpView,
            int width, int height) {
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

    private static Result handlePointer(Hero hero, List<Equipment> shopInventory,
            MerchantState state, BackpackView bpView,
            int width, int height, PointerEvent pe) {
        state.pointerX = pe.location().x();
        state.pointerY = pe.location().y();

        if (pe.action() == PointerEvent.Action.POINTER_DOWN) {
            return handleClick(hero, shopInventory, state, bpView, width, height, pe);
        }
        return null;
    }

    private static Result handleKeyboard(KeyboardEvent ke, Hero hero,
            List<Equipment> shopInventory,
            MerchantState state) {
        if (ke.action() != KeyboardEvent.Action.KEY_PRESSED)
            return null;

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
        return null;
    }

    private static Result handleClick(Hero hero, List<Equipment> shopInventory,
            MerchantState state, BackpackView bpView,
            int width, int height, PointerEvent pe) {
        int x = pe.location().x();
        int y = pe.location().y();

        // Boutons (Leave / Rotate / Trash)
        Result btnRes = handleButtons(hero, shopInventory, state, width, height, x, y);
        if (btnRes != null || getRotateButton(width, height).contains(x, y)
                || getTrashButton(width, height).contains(x, y)) {
            return btnRes;
        }

        // Interaction boutique / sac
        return handleShopInteraction(hero, shopInventory, state, bpView, width, height, x, y);
    }

    private static Result handleButtons(Hero hero, List<Equipment> shopInventory,
            MerchantState state, int w, int h,
            int x, int y) {
        if (getLeaveButton(w, h).contains(x, y)) {
            // On annule ce qui est en main (refund ou retour sac),
            // puis on revalide les flottants. On ne quitte que si tout est nettoyé.
            cancelHeldItem(hero, shopInventory, state);
            ViewUtils.revalidateFloatingItems(hero.backpack(), state.floatingItems);
            if (state.heldItem == null && state.floatingItems.isEmpty()) {
                return Result.CONTINUE;
            }
            return null;
        }
        if (getRotateButton(w, h).contains(x, y)) {
            rotateHeldItem(state);
        }
        if (getTrashButton(w, h).contains(x, y)) {
            trashHeldItem(state);
        }
        return null;
    }

    private static Result handleShopInteraction(Hero hero, List<Equipment> shopInventory,
            MerchantState state, BackpackView bpView,
            int w, int height, int x, int y) {
        if (state.heldItem == null) {
            return tryPickUpOrBuy(hero, shopInventory, state, bpView, w, x, y);
        }
        return tryPlaceOrCancel(hero, shopInventory, state, bpView, x, y);
    }

    private static Result tryPickUpOrBuy(Hero hero, List<Equipment> shopInventory,
            MerchantState state, BackpackView bpView,
            int w, int x, int y) {
        if (tryBuyFromShop(hero, shopInventory, state, w, x, y))
            return null;
        if (tryPickUpFromBackpack(state, bpView, hero.backpack(), x, y))
            return null;
        if (tryPickUpFloating(state, bpView, x, y))
            return null;
        return null;
    }

    private static Result tryPlaceOrCancel(Hero hero, List<Equipment> shopInventory,
            MerchantState state, BackpackView bpView,
            int x, int y) {
        // Si on relâche au-dessus de la zone du shop (au-dessus du sac), on annule
        if (y < bpView.yOrigin() - 20) {
            cancelHeldItem(hero, shopInventory, state);
            return null;
        }

        boolean dropped = ViewUtils.tryDrop(bpView, hero.backpack(), state.heldItem,
                x, y, state.floatingItems);
        if (dropped) {
            state.heldItem = null;
        }
        ViewUtils.revalidateFloatingItems(hero.backpack(), state.floatingItems);
        return null;
    }

    // ---------------------------------------------------------------------------
    // Logique métier (achat / annulation / rotation / trash)
    // ---------------------------------------------------------------------------

    private static boolean tryBuyFromShop(Hero hero, List<Equipment> shopInventory,
            MerchantState state, int w, int x, int y) {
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

    private static void cancelHeldItem(Hero hero, List<Equipment> shopInventory,
            MerchantState state) {
        if (state.heldItem == null)
            return;

        if (state.heldItemFromShop) {
            // Refund or + retour en shop
            hero.backpack().collectGold(ITEM_PRICE);
            shopInventory.add(state.heldItem);
        } else {
            // Item venant du sac : on essaie de le remettre à sa position d’origine
            if (hero.backpack().canPlaceEquipment(state.heldItem, state.originalRow, state.originalCol)) {
                hero.backpack().addEquipment(state.heldItem, state.originalRow, state.originalCol);
            } else {
                state.floatingItems.add(
                        new FloatingItem(state.heldItem, state.originalRow, state.originalCol));
            }
        }
        state.heldItem = null;
    }

    // ---------------------------------------------------------------------------
    // Logique backpack (pickup / floating)
    // ---------------------------------------------------------------------------

    private static boolean tryPickUpFromBackpack(MerchantState state, BackpackView bpView,
            Backpack backpack, int x, int y) {
        try {
            int row = bpView.rowFromY(y);
            int col = bpView.columnFromX(x);
            Equipment eq = backpack.equipmentAt(row, col);
            if (eq != null) {
                var pos = backpack.getPosition(eq);
                state.originalRow = pos.row();
                state.originalCol = pos.col();
                state.heldItemFromShop = false;
                backpack.removeEquipment(eq);
                state.heldItem = eq;
                return true;
            }
        } catch (IllegalArgumentException e) {
            // hors sac
        }
        return false;
    }

    private static boolean tryPickUpFloating(MerchantState state, BackpackView bpView,
            int x, int y) {
        try {
            int row = bpView.rowFromY(y);
            int col = bpView.columnFromX(x);
            for (int i = 0; i < state.floatingItems.size(); i++) {
                FloatingItem fi = state.floatingItems.get(i);
                if (fi.containsClick(row, col)) {
                    state.originalRow = fi.row();
                    state.originalCol = fi.col();
                    state.heldItemFromShop = false;
                    state.floatingItems.remove(i);
                    state.heldItem = fi.equipment();
                    return true;
                }
            }
        } catch (IllegalArgumentException e) {
            // hors sac
        }
        return false;
    }

    // ---------------------------------------------------------------------------
    // Rendu
    // ---------------------------------------------------------------------------

    private static void renderMerchant(ApplicationContext context, Hero hero,
            List<Equipment> shopInventory,
            MerchantState state, BackpackView bpView,
            int w, int h) {
        context.renderFrame(g -> {
            drawBackground(g, w, h);
            drawText(g, hero, w);
            drawShopItems(g, shopInventory, w);
            bpView.draw(g, hero.backpack());

            // Items flottants
            for (FloatingItem fi : state.floatingItems) {
                ViewUtils.drawFloatingItem(g, bpView, fi);
            }

            drawButtons(g, w, h);

            // Item tenu
            if (state.heldItem != null) {
                drawHeldItem(g, bpView, state.heldItem,
                        state.pointerX, state.pointerY, hero.backpack());
            }
        });
    }

    private static void drawBackground(Graphics2D g, int w, int h) {
        g.setColor(BG_COLOR);
        g.fill(new Rectangle2D.Float(0, 0, w, h));
    }

    private static void drawText(Graphics2D g, Hero hero, int w) {
        g.setColor(Color.WHITE);
        ViewUtils.drawCenteredString(g, "THE MERCHANT", w / 2, 30);
        ViewUtils.drawCenteredString(g,
                "Your Gold: " + hero.backpack().getGoldAmount(), w / 2, 50);
        ViewUtils.drawCenteredString(g,
                "Drag items to buy (" + ITEM_PRICE + " Gold). 'D' to Trash.", w / 2, 70);
    }

    private static void drawShopItems(Graphics2D g, List<Equipment> shopInventory, int w) {
        int shopStartX = (w - (shopInventory.size() * 150)) / 2;
        int shopStartY = 100;
        for (int i = 0; i < shopInventory.size(); i++) {
            drawShopItem(g, shopInventory.get(i), shopStartX, shopStartY, i);
        }
    }

    private static void drawButtons(Graphics2D g, int w, int h) {
        ViewUtils.drawButton(g, getLeaveButton(w, h), "Leave");
        ViewUtils.drawButton(g, getRotateButton(w, h), "Rotate (R)");
        ViewUtils.drawButton(g, getTrashButton(w, h), "Trash (D)");
    }

    private static void drawShopItem(Graphics2D g, Equipment eq,
            int startX, int startY, int index) {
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
            g.fillRect(x + pos.col() * cellSize, y + pos.row() * cellSize,
                    cellSize - 2, cellSize - 2);
        }
    }

    private static void drawHeldItem(Graphics2D g, BackpackView bpView,
            Equipment item, int x, int y,
            Backpack backpack) {
        int row = -1;
        int col = -1;
        boolean valid = false;

        try {
            row = bpView.rowFromY(y);
            col = bpView.columnFromX(x);
            if (ViewUtils.isValidGridPos(backpack, row, col)) {
                valid = backpack.canPlaceEquipment(item, row, col);
            } else {
                row = -1;
                col = -1;
            }
        } catch (IllegalArgumentException e) {
            // hors sac => prévisualisation libre
        }

        int drawX = x;
        int drawY = y;
        // Snap sur la grille si on est dans le sac, comme InventoryView
        if (row != -1 && col != -1) {
            drawX = bpView.xFromColumn(col);
            drawY = bpView.yFromRow(row);
        }

        ViewUtils.drawItemShape(g, bpView, item, drawX, drawY, valid);
    }
}
