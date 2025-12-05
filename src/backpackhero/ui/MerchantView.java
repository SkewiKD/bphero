package backpackhero.ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.util.List;

import com.github.forax.zen.ApplicationContext;
import com.github.forax.zen.KeyboardEvent;
import com.github.forax.zen.PointerEvent;

import backpackhero.model.Hero;
import backpackhero.model.Room;
import backpackhero.model.item.Equipment;

public class MerchantView {
    private static final Color BG_COLOR = new Color(70, 50, 30); // brownish

    public static Result merchantLoop(ApplicationContext context, Hero hero, Room room) {
        var screenInfo = context.getScreenInfo();
        BackpackView bpView = ViewUtils.createCenteredBackpackView(
                screenInfo.width(), screenInfo.height(), hero.backpack(), 0.45, 20);

        ItemManagementState state = new ItemManagementState();

        while (true) {
            renderMerchant(context, hero, room, state, bpView,
                    screenInfo.width(), screenInfo.height());
            Result res = handleInput(context, hero, room, state, bpView,
                    screenInfo.width(), screenInfo.height());
            if (res != null) {
                hero.backpack().applyPassivesTo(hero);
                return res;
            }
        }
    }

    private static Rectangle2D.Float getShopItemBounds(int startX, int startY, int index) {
        return new Rectangle2D.Float(startX + index * 150, startY, 120, 160);
    }

    // ---------------------------------------------------------------------------
    // Input
    // ---------------------------------------------------------------------------

    private static Result handleInput(ApplicationContext context, Hero hero,
            Room room, ItemManagementState state, BackpackView bpView,
            int width, int height) {
        var event = context.pollOrWaitEvent(10);

        switch (event) {
            case null -> {
                return null;
            }
            case KeyboardEvent ke -> {
                return handleKeyboard(ke, hero, room, state);
            }
            case PointerEvent pe -> {
                return handlePointer(hero, room, state, bpView, width, height, pe);
            }
            default -> {
                return null;
            }
        }
    }

    private static Result handlePointer(Hero hero, Room room,
            ItemManagementState state, BackpackView bpView,
            int width, int height, PointerEvent pe) {
        state.setPointerPosition(pe.location().x(), pe.location().y());

        if (pe.action() == PointerEvent.Action.POINTER_DOWN) {
            return handleClick(hero, room, state, bpView, width, height, pe);
        }
        return null;
    }

    private static Result handleKeyboard(KeyboardEvent ke, Hero hero,
            Room room, ItemManagementState state) {
        if (ke.action() != KeyboardEvent.Action.KEY_PRESSED)
            return null;

        if (ke.key() == KeyboardEvent.Key.Q) {
            cancelHeldItem(hero, room, state);
            return Result.QUIT;
        }
        if (ke.key() == KeyboardEvent.Key.R) {
            ViewUtils.rotateHeldItem(state);
        }
        if (ke.key() == KeyboardEvent.Key.D) {
            ViewUtils.trashHeldItem(state);
        }
        return null;
    }

    private static Result handleClick(Hero hero, Room room,
            ItemManagementState state, BackpackView bpView,
            int width, int height, PointerEvent pe) {
        int x = pe.location().x();
        int y = pe.location().y();

        Result btnRes = handleButtons(hero, room, state, width, height, x, y);
        if (btnRes != null || ViewUtils.getTrashButton(width, height).contains(x, y)) {
            return btnRes;
        }

        return handleShopInteraction(hero, room, state, bpView, width, height, x, y);
    }

    private static Result handleButtons(Hero hero, Room room,
            ItemManagementState state, int w, int h, int x, int y) {
        if (ViewUtils.getLeaveButton(w, h).contains(x, y)) {
            cancelHeldItem(hero, room, state);
            ViewUtils.revalidateFloatingItems(hero.backpack(), state.getFloatingItems());
            if (state.getHeldItem() == null && state.getFloatingItems().isEmpty()) {
                return Result.CONTINUE;
            }
            return null;
        }
        if (ViewUtils.getTrashButton(w, h).contains(x, y)) {
            ViewUtils.trashHeldItem(state);
        }
        return null;
    }

    private static Result handleShopInteraction(Hero hero, Room room,
            ItemManagementState state, BackpackView bpView,
            int w, int height, int x, int y) {
        if (state.getHeldItem() == null) {
            return tryPickUpOrBuy(hero, room, state, bpView, w, x, y);
        }
        return tryPlaceOrCancel(hero, room, state, bpView, x, y);
    }

    private static Result tryPickUpOrBuy(Hero hero, Room room,
            ItemManagementState state, BackpackView bpView,
            int w, int x, int y) {
        if (tryBuyFromShop(hero, room, state, w, x, y))
            return null;

        Equipment fromFloating = ViewUtils.tryPickUpFloating(bpView, state, x, y);
        if (fromFloating != null) {
            state.setHeldItem(fromFloating);
            return null;
        }

        Equipment fromBp = ViewUtils.tryPickUpFromBackpack(bpView, hero.backpack(), x, y, state);
        if (fromBp != null) {
            state.setHeldItem(fromBp);
            return null;
        }
        return null;
    }

    private static Result tryPlaceOrCancel(Hero hero, Room room,
            ItemManagementState state, BackpackView bpView,
            int x, int y) {
        if (y < bpView.yOrigin() - 20) {
            cancelHeldItem(hero, room, state);
            return null;
        }

        boolean dropped = ViewUtils.tryDrop(bpView, hero.backpack(), state.getHeldItem(),
                x, y, state.getFloatingItems());
        if (dropped) {
            state.clearHeldItem();
        }
        ViewUtils.revalidateFloatingItems(hero.backpack(), state.getFloatingItems());
        return null;
    }

    // ---------------------------------------------------------------------------
    // Logique métier (achat / annulation)
    // ---------------------------------------------------------------------------

    private static boolean tryBuyFromShop(Hero hero, Room room,
            ItemManagementState state, int w, int x, int y) {
        List<Equipment> shopInventory = room.getRoomInventory();
        int shopStartX = (w - (shopInventory.size() * 150)) / 2;
        int shopStartY = 100;

        for (int i = 0; i < shopInventory.size(); i++) {
            if (getShopItemBounds(shopStartX, shopStartY, i).contains(x, y)) {
                int price = room.getItemPrice(i);
                if (hero.backpack().payGold(price)) {
                    state.setHeldItem(shopInventory.remove(i));
                    state.setHeldItemFromExternal(true);
                    state.setPaidPrice(price);
                    // Supprimer le prix correspondant
                    if (i < room.getItemPrices().size()) {
                        room.getItemPrices().remove(i);
                    }
                }
                return true;
            }
        }
        return false;
    }

    private static void cancelHeldItem(Hero hero, Room room,
            ItemManagementState state) {
        if (state.getHeldItem() == null)
            return;

        if (state.isHeldItemFromExternal()) {
            // Refund du prix payé + retour en shop
            hero.backpack().collectGold(state.getPaidPrice());
            room.getRoomInventory().add(state.getHeldItem());
            room.getItemPrices().add(state.getPaidPrice());
            state.clearHeldItem();
        } else {
            ViewUtils.cancelHeldItemToBackpack(hero.backpack(), state);
        }
    }

    // ---------------------------------------------------------------------------
    // Rendu
    // ---------------------------------------------------------------------------

    private static void renderMerchant(ApplicationContext context, Hero hero,
            Room room, ItemManagementState state, BackpackView bpView,
            int w, int h) {
        context.renderFrame(g -> {
            drawBackground(g, w, h);
            drawText(g, hero, w);
            drawShopItems(g, room, w);
            bpView.draw(g, hero.backpack());

            for (FloatingItem fi : state.getFloatingItems()) {
                ViewUtils.drawFloatingItem(g, bpView, fi);
            }

            drawButtons(g, w, h);

            if (state.getHeldItem() != null) {
                ViewUtils.drawHeldItem(g, bpView, state.getHeldItem(),
                        state.getPointerX(), state.getPointerY(), hero.backpack());
            }
        });
    }

    private static void drawBackground(Graphics2D g, int w, int h) {
        ViewUtils.drawBackground(g, BG_COLOR, w, h);
    }

    private static void drawText(Graphics2D g, Hero hero, int w) {
        g.setColor(Color.WHITE);
        ViewUtils.drawCenteredString(g, "THE MERCHANT", w / 2, 30);
        ViewUtils.drawCenteredString(g,
                "Your Gold: " + hero.backpack().getGoldAmount(), w / 2, 50);
        ViewUtils.drawCenteredString(g,
                "Drag items to buy. 'D' to Trash.", w / 2, 70);
    }

    private static void drawShopItems(Graphics2D g, Room room, int w) {
        List<Equipment> shopInventory = room.getRoomInventory();
        int shopStartX = (w - (shopInventory.size() * 150)) / 2;
        int shopStartY = 100;
        for (int i = 0; i < shopInventory.size(); i++) {
            int price = room.getItemPrice(i);
            drawShopItem(g, shopInventory.get(i), price, shopStartX, shopStartY, i);
        }
    }

    private static void drawButtons(Graphics2D g, int w, int h) {
        ViewUtils.drawButton(g, ViewUtils.getLeaveButton(w, h), "Leave");
        ViewUtils.drawButton(g, ViewUtils.getTrashButton(w, h), "Trash (D)");
    }

    private static void drawShopItem(Graphics2D g, Equipment eq, int price,
            int startX, int startY, int index) {
        var bounds = getShopItemBounds(startX, startY, index);
        g.setColor(Color.DARK_GRAY);
        g.fill(bounds);
        g.setColor(Color.WHITE);
        g.draw(bounds);

        g.drawString(price + " G", (int) bounds.x + 10, (int) bounds.y + 20);
        g.drawString(eq.item().getName(), (int) bounds.x + 10, (int) bounds.y + 40);

        drawItemPreview(g, eq, (int) bounds.x + 10, (int) bounds.y + 60);
    }

    private static void drawItemPreview(Graphics2D g, Equipment eq, int x, int y) {
        ViewUtils.drawItemPreviewWithBackground(g, eq, x, y, 20);
    }
}
