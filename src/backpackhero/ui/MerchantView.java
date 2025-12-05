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
    private static final int ITEM_PRICE = 10;

    public static Result merchantLoop(ApplicationContext context, Hero hero, Room room) {
        var screenInfo = context.getScreenInfo();
        BackpackView bpView = ViewUtils.createCenteredBackpackView(
                screenInfo.width(), screenInfo.height(), hero.backpack(), 0.45, 20);

        ItemManagementState state = new ItemManagementState();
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
            ItemManagementState state, BackpackView bpView,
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
            ItemManagementState state, BackpackView bpView,
            int width, int height, PointerEvent pe) {
        state.setPointerPosition(pe.location().x(), pe.location().y());

        if (pe.action() == PointerEvent.Action.POINTER_DOWN) {
            return handleClick(hero, shopInventory, state, bpView, width, height, pe);
        }
        return null;
    }

    private static Result handleKeyboard(KeyboardEvent ke, Hero hero,
            List<Equipment> shopInventory,
            ItemManagementState state) {
        if (ke.action() != KeyboardEvent.Action.KEY_PRESSED)
            return null;

        if (ke.key() == KeyboardEvent.Key.Q) {
            cancelHeldItem(hero, shopInventory, state);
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

    private static Result handleClick(Hero hero, List<Equipment> shopInventory,
            ItemManagementState state, BackpackView bpView,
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
            ItemManagementState state, int w, int h,
            int x, int y) {
        if (getLeaveButton(w, h).contains(x, y)) {
            cancelHeldItem(hero, shopInventory, state);
            ViewUtils.revalidateFloatingItems(hero.backpack(), state.getFloatingItems());
            if (state.getHeldItem() == null && state.getFloatingItems().isEmpty()) {
                return Result.CONTINUE;
            }
            return null;
        }
        if (getRotateButton(w, h).contains(x, y)) {
            ViewUtils.rotateHeldItem(state);
        }
        if (getTrashButton(w, h).contains(x, y)) {
            ViewUtils.trashHeldItem(state);
        }
        return null;
    }

    private static Result handleShopInteraction(Hero hero, List<Equipment> shopInventory,
            ItemManagementState state, BackpackView bpView,
            int w, int height, int x, int y) {
        if (state.getHeldItem() == null) {
            return tryPickUpOrBuy(hero, shopInventory, state, bpView, w, x, y);
        }
        return tryPlaceOrCancel(hero, shopInventory, state, bpView, x, y);
    }

    private static Result tryPickUpOrBuy(Hero hero, List<Equipment> shopInventory,
            ItemManagementState state, BackpackView bpView,
            int w, int x, int y) {
        if (tryBuyFromShop(hero, shopInventory, state, w, x, y))
            return null;

        Equipment fromBp = ViewUtils.tryPickUpFromBackpack(bpView, hero.backpack(), x, y, state);
        if (fromBp != null) {
            state.setHeldItem(fromBp);
            return null;
        }

        Equipment fromFloating = ViewUtils.tryPickUpFloating(bpView, state, x, y);
        if (fromFloating != null) {
            state.setHeldItem(fromFloating);
            return null;
        }
        return null;
    }

    private static Result tryPlaceOrCancel(Hero hero, List<Equipment> shopInventory,
            ItemManagementState state, BackpackView bpView,
            int x, int y) {
        // Si on relâche au-dessus de la zone du shop (au-dessus du sac), on annule
        if (y < bpView.yOrigin() - 20) {
            cancelHeldItem(hero, shopInventory, state);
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

    private static boolean tryBuyFromShop(Hero hero, List<Equipment> shopInventory,
            ItemManagementState state, int w, int x, int y) {
        int shopStartX = (w - (shopInventory.size() * 150)) / 2;
        int shopStartY = 100;
        for (int i = 0; i < shopInventory.size(); i++) {
            if (getShopItemBounds(shopStartX, shopStartY, i).contains(x, y)) {
                if (hero.backpack().payGold(ITEM_PRICE)) {
                    state.setHeldItem(shopInventory.remove(i));
                    state.setHeldItemFromExternal(true);
                }
                return true;
            }
        }
        return false;
    }

    private static void cancelHeldItem(Hero hero, List<Equipment> shopInventory,
            ItemManagementState state) {
        if (state.getHeldItem() == null)
            return;

        if (state.isHeldItemFromExternal()) {
            // Refund or + retour en shop
            hero.backpack().collectGold(ITEM_PRICE);
            shopInventory.add(state.getHeldItem());
        } else {
            // Item venant du sac : on essaie de le remettre à sa position d'origine
            if (hero.backpack().canPlaceEquipment(state.getHeldItem(),
                    state.getOriginalRow(), state.getOriginalCol())) {
                hero.backpack().addEquipment(state.getHeldItem(),
                        state.getOriginalRow(), state.getOriginalCol());
            } else {
                state.getFloatingItems().add(
                        new FloatingItem(state.getHeldItem(), state.getOriginalRow(), state.getOriginalCol()));
            }
        }
        state.clearHeldItem();
    }

    // ---------------------------------------------------------------------------
    // Rendu
    // ---------------------------------------------------------------------------

    private static void renderMerchant(ApplicationContext context, Hero hero,
            List<Equipment> shopInventory,
            ItemManagementState state, BackpackView bpView,
            int w, int h) {
        context.renderFrame(g -> {
            drawBackground(g, w, h);
            drawText(g, hero, w);
            drawShopItems(g, shopInventory, w);
            bpView.draw(g, hero.backpack());

            // Items flottants
            for (FloatingItem fi : state.getFloatingItems()) {
                ViewUtils.drawFloatingItem(g, bpView, fi);
            }

            drawButtons(g, w, h);

            // Item tenu
            if (state.getHeldItem() != null) {
                ViewUtils.drawHeldItem(g, bpView, state.getHeldItem(),
                        state.getPointerX(), state.getPointerY(), hero.backpack());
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
}
