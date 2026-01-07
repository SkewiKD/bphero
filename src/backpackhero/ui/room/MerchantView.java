package backpackhero.ui.room;

import backpackhero.ui.App;
import backpackhero.ui.BackgroundType;
import backpackhero.ui.inventory.BackpackView;
import backpackhero.ui.inventory.FloatingItem;
import backpackhero.ui.inventory.ItemManagementState;
import backpackhero.ui.Result;
import backpackhero.ui.ViewUtils;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.util.Objects;

import com.github.forax.zen.ApplicationContext;
import com.github.forax.zen.KeyboardEvent;
import com.github.forax.zen.PointerEvent;

import backpackhero.model.Hero;
import backpackhero.model.Room;
import backpackhero.model.item.Equipment;

/**
 * Merchant shop interaction screen.
 * Displays purchasable items with shape previews and handles gold transactions.
 * Items and prices are provided by the {@link Room} model.
 */
public class MerchantView {

    /**
     * Runs the merchant shop interaction loop.
     * Displays shop items with shape previews and handles purchases.
     *
     * @param context Zen5 application context
     * @param hero    the hero
     * @param room    the merchant room containing inventory and prices
     * @return Result indicating navigation intent
     */
    public static Result merchantLoop(ApplicationContext context, Hero hero, Room room) {
        Objects.requireNonNull(context, "context");
        Objects.requireNonNull(hero, "hero");
        Objects.requireNonNull(room, "room");
        var screenInfo = context.getScreenInfo();
        var bpView = ViewUtils.createCenteredBackpackView(
                screenInfo.width(), screenInfo.height(), hero.backpack(), 0.5, 50);

        var state = new ItemManagementState();

        while (true) {
            renderMerchant(context, hero, room, state, bpView,
                    screenInfo.width(), screenInfo.height());
            var res = handleInput(context, hero, room, state, bpView,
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
            return Result.QUIT;
        }
        ViewUtils.handleCommonItemKeys(ke.key(), state);
        return null;
    }

    private static Result handleClick(Hero hero, Room room,
            ItemManagementState state, BackpackView bpView,
            int width, int height, PointerEvent pe) {
        var x = pe.location().x();
        var y = pe.location().y();

        // Handle sell button toggle
        if (ViewUtils.getSellButton(width, height).contains(x, y)) {
            state.toggleSellMode();
            return null;
        }

        // If in sell mode, only allow selling (no picking up items)
        if (state.isSellMode()) {
            if (state.getHeldItem() == null) {
                trySellFromBackpack(hero, bpView, x, y);
            }
            return null; // Block all other interactions in sell mode
        }

        var btnRes = handleButtons(hero, room, state, width, height, x, y);
        if (btnRes != null || ViewUtils.getTrashButton(width, height).contains(x, y)) {
            return btnRes;
        }

        return handleShopInteraction(hero, room, state, bpView, width, height, x, y);
    }

    private static boolean trySellFromBackpack(Hero hero, BackpackView bpView, int x, int y) {
        var backpack = hero.backpack();
        try {
            var row = bpView.rowFromY(y);
            var col = bpView.columnFromX(x);

            var eq = backpack.equipmentAt(row, col);
            if (eq == null)
                return false;

            var sellPrice = eq.item().getSellPrice();
            if (sellPrice <= 0)
                return false; // Cannot sell this item

            backpack.removeEquipment(eq);
            backpack.collectGold(sellPrice);
            return true;
        } catch (IllegalArgumentException e) {
            // Click was outside backpack bounds
            return false;
        }
    }

    private static Result handleButtons(Hero hero, Room room,
            ItemManagementState state, int w, int h, int x, int y) {
        if (ViewUtils.getLeaveButton(w, h).contains(x, y)) {
            if (state.getHeldItem() != null && state.isHeldItemFromExternal()) {
                return null;
            }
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

        var fromFloating = ViewUtils.tryPickUpFloating(bpView, state, x, y);
        if (fromFloating != null) {
            state.setHeldItem(fromFloating);
            return null;
        }

        var fromBp = ViewUtils.tryPickUpFromBackpack(bpView, hero.backpack(), x, y, state);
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
            return null;
        }

        var dropped = ViewUtils.tryDrop(bpView, hero.backpack(), state.getHeldItem(),
                x, y, state.getFloatingItems(), state);
        if (dropped) {
            state.clearHeldItem();
        }
        ViewUtils.revalidateFloatingItems(hero.backpack(), state.getFloatingItems());
        return null;
    }

    private static boolean tryBuyFromShop(Hero hero, Room room,
            ItemManagementState state, int w, int x, int y) {
        var shopInventory = room.getRoomInventory();
        var shopStartX = (w - (shopInventory.size() * 150)) / 2;
        var shopStartY = 100;

        for (var i = 0; i < shopInventory.size(); i++) {
            if (getShopItemBounds(shopStartX, shopStartY, i).contains(x, y)) {
                var price = room.getItemPrice(i);
                if (hero.backpack().payGold(price)) {
                    state.setHeldItem(shopInventory.remove(i));
                    state.setHeldItemFromExternal(true);
                    state.setGrabOffset(0, 0);
                    if (i < room.getItemPrices().size()) {
                        room.getItemPrices().remove(i);
                    }
                }
                return true;
            }
        }
        return false;
    }

    private static void renderMerchant(ApplicationContext context, Hero hero,
            Room room, ItemManagementState state, BackpackView bpView,
            int w, int h) {
        context.renderFrame(g -> {
            drawBackground(g, w, h);
            drawText(g, hero, w, state.isSellMode());
            drawShopItems(g, room, w);
            bpView.draw(g, hero.backpack());

            // Draw sell prices overlay when in sell mode
            if (state.isSellMode()) {
                drawSellPrices(g, hero, bpView);
            }

            for (FloatingItem fi : state.getFloatingItems()) {
                ViewUtils.drawFloatingItem(g, bpView, fi);
            }

            drawButtons(g, w, h, state.isSellMode());

            var heldItem = state.getHeldItem();
            if (heldItem != null) {
                ViewUtils.drawHeldItem(g, bpView, heldItem,
                        state.getPointerX(), state.getPointerY(), hero.backpack(), state);
            }
        });
    }

    private static void drawSellPrices(Graphics2D g, Hero hero, BackpackView bpView) {
        var backpack = hero.backpack();
        for (var eq : backpack.getEquipments()) {
            var pos = backpack.getPosition(eq);
            if (pos == null)
                continue;

            var sellPrice = eq.item().getSellPrice();
            var x = bpView.xFromColumn(pos.col());
            var y = bpView.yFromRow(pos.row());

            // Draw gold price badge
            if (sellPrice > 0) {
                g.setColor(new Color(0, 0, 0, 180));
                g.fillRoundRect(x, y, 40, 18, 5, 5);
                g.setColor(Color.YELLOW);
                g.drawString(sellPrice + " G", x + 4, y + 13);
            } else {
                // Item cannot be sold
                g.setColor(new Color(100, 0, 0, 180));
                g.fillRoundRect(x, y, 40, 18, 5, 5);
                g.setColor(Color.RED);
                g.drawString("N/A", x + 8, y + 13);
            }
        }
    }

    private static void drawBackground(Graphics2D g, int w, int h) {
        var background = App.getBackgrounds().image(BackgroundType.MERCHANT);
        ViewUtils.drawBackground(g, background, w, h);
    }

    private static void drawText(Graphics2D g, Hero hero, int w, boolean sellMode) {
        g.setColor(Color.WHITE);
        ViewUtils.drawCenteredString(g, "THE MERCHANT", w / 2, 30);
        ViewUtils.drawCenteredString(g,
                "Your Gold: " + hero.backpack().getGoldAmount(), w / 2, 50);
        if (sellMode) {
            g.setColor(Color.YELLOW);
            ViewUtils.drawCenteredString(g, "SELL MODE: Click an item to sell", w / 2, 70);
        } else {
            ViewUtils.drawCenteredString(g, "Drag items to buy. 'D' to Trash.", w / 2, 70);
        }
    }

    private static void drawShopItems(Graphics2D g, Room room, int w) {
        var shopInventory = room.getRoomInventory();
        var shopStartX = (w - (shopInventory.size() * 150)) / 2;
        var shopStartY = 100;
        for (var i = 0; i < shopInventory.size(); i++) {
            var price = room.getItemPrice(i);
            drawShopItem(g, shopInventory.get(i), price, shopStartX, shopStartY, i);
        }
    }

    private static void drawButtons(Graphics2D g, int w, int h, boolean sellMode) {
        ViewUtils.drawButton(g, ViewUtils.getLeaveButton(w, h), "Leave");
        ViewUtils.drawButton(g, ViewUtils.getTrashButton(w, h), "Trash (D)");
        var sellBtn = ViewUtils.getSellButton(w, h);
        if (sellMode) {
            g.setColor(Color.YELLOW);
            g.fill(sellBtn);
            g.setColor(Color.BLACK);
            ViewUtils.drawCenteredString(g, "SELL", (int) (sellBtn.x + sellBtn.width / 2), (int) (sellBtn.y + 25));
            g.setColor(Color.WHITE);
            g.draw(sellBtn);
        } else {
            ViewUtils.drawButton(g, sellBtn, "Sell");
        }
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

        ViewUtils.drawItemPreview(g, eq, (int) bounds.x + 10, (int) bounds.y + 60, 20);
    }
}
