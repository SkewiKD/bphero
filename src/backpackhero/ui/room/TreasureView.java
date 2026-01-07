package backpackhero.ui.room;

import backpackhero.ui.App;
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

import java.util.List;

/**
 * Treasure room interaction screen.
 * Allows free item pickup with drag-and-drop placement in the backpack.
 */
public class TreasureView {
    private static final int PREVIEW_CELL_SIZE = 30;

    /**
     * Runs the treasure room interaction loop.
     *
     * @param context Zen5 application context
     * @param hero    the hero
     * @param room    the treasure room containing loot
     * @return Result indicating navigation intent
     */
    public static Result treasureLoop(ApplicationContext context, Hero hero, Room room) {
        Objects.requireNonNull(context, "context");
        Objects.requireNonNull(hero, "hero");
        Objects.requireNonNull(room, "room");
        var screenInfo = context.getScreenInfo();

        var bpView = ViewUtils.createCenteredBackpackView(
                screenInfo.width(), screenInfo.height(), hero.backpack(), 0.5, 50);

        var state = new ItemManagementState();
        var treasure = new java.util.ArrayList<>(room.getRoomInventory());

        while (true) {
            renderTreasure(context, hero, treasure, state, bpView,
                    screenInfo.width(), screenInfo.height());
            var res = handleInput(context, hero, treasure, state, bpView,
                    screenInfo.width(), screenInfo.height());
            if (res != null) {
                hero.backpack().applyPassivesTo(hero);
                return res;
            }
        }
    }

    private static Rectangle2D.Float getTreasureItemBounds(int width, int height, int index) {
        int itemWidth = 100;
        int gap = 20;
        int startX = width / 2 - 60; // Centered area for items
        return new Rectangle2D.Float(startX + index * (itemWidth + gap), 100, itemWidth, 120);
    }

    private static Result handleInput(ApplicationContext context, Hero hero,
            List<Equipment> treasure, ItemManagementState state,
            BackpackView bpView, int width, int height) {
        var event = context.pollOrWaitEvent(10);

        switch (event) {
            case null -> {
                return null;
            }
            case KeyboardEvent ke -> {
                return handleKeyboard(ke, hero, treasure, state);
            }
            case PointerEvent pe -> {
                return handlePointer(hero, treasure, state, bpView, width, height, pe);
            }
            default -> {
                return null;
            }
        }
    }

    private static Result handleKeyboard(KeyboardEvent ke, Hero hero,
            List<Equipment> treasure, ItemManagementState state) {
        if (ke.action() != KeyboardEvent.Action.KEY_PRESSED)
            return null;

        if (ke.key() == KeyboardEvent.Key.Q) {
            cancelHeldItem(hero, treasure, state);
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

    private static Result handlePointer(Hero hero, List<Equipment> treasure,
            ItemManagementState state, BackpackView bpView,
            int width, int height, PointerEvent pe) {
        state.setPointerPosition(pe.location().x(), pe.location().y());

        if (pe.action() == PointerEvent.Action.POINTER_DOWN) {
            return handleClick(hero, treasure, state, bpView, width, height, pe);
        }
        return null;
    }

    private static Result handleClick(Hero hero, List<Equipment> treasure,
            ItemManagementState state, BackpackView bpView,
            int width, int height, PointerEvent pe) {
        var x = pe.location().x();
        var y = pe.location().y();

        var btnRes = handleButtons(hero, treasure, state, width, height, x, y);
        if (btnRes != null || ViewUtils.getTrashButton(width, height).contains(x, y)) {
            return btnRes;
        }

        return handleTreasureInteraction(hero, treasure, state, bpView, width, height, x, y);
    }

    private static Result handleButtons(Hero hero, List<Equipment> treasure,
            ItemManagementState state, int w, int h, int x, int y) {
        if (ViewUtils.getLeaveButton(w, h).contains(x, y)) {
            cancelHeldItem(hero, treasure, state);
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

    private static Result handleTreasureInteraction(Hero hero, List<Equipment> treasure,
            ItemManagementState state, BackpackView bpView,
            int w, int h, int x, int y) {
        if (state.getHeldItem() == null) {
            return tryPickUp(hero, treasure, state, bpView, w, h, x, y);
        }
        return tryPlace(hero, treasure, state, bpView, w, h, x, y);
    }

    private static Result tryPickUp(Hero hero, List<Equipment> treasure,
            ItemManagementState state, BackpackView bpView,
            int w, int h, int x, int y) {
        // Check each treasure item
        for (int i = 0; i < treasure.size(); i++) {
            if (getTreasureItemBounds(w, h, i).contains(x, y)) {
                state.setHeldItem(treasure.remove(i));
                state.setHeldItemFromExternal(true);
                state.setGrabOffset(0, 0);
                return null;
            }
        }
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

    private static Result tryPlace(Hero hero, List<Equipment> treasure,
            ItemManagementState state, BackpackView bpView,
            int w, int h, int x, int y) {
        var dropped = ViewUtils.tryDrop(bpView, hero.backpack(), state.getHeldItem(),
                x, y, state.getFloatingItems(), state);
        if (dropped) {
            state.clearHeldItem();
        } else {
            // Return item to treasure if clicking on chest area
            var firstBounds = getTreasureItemBounds(w, h, 0);
            if (firstBounds.contains(x, y) && state.isHeldItemFromExternal()) {
                treasure.add(state.getHeldItem());
                state.clearHeldItem();
            }
        }

        ViewUtils.revalidateFloatingItems(hero.backpack(), state.getFloatingItems());
        return null;
    }

    private static void cancelHeldItem(Hero hero, List<Equipment> treasure,
            ItemManagementState state) {
        if (state.getHeldItem() == null)
            return;

        if (state.isHeldItemFromExternal()) {
            treasure.add(0, state.getHeldItem());
            state.clearHeldItem();
        }
    }

    private static void renderTreasure(ApplicationContext context, Hero hero,
            List<Equipment> treasure, ItemManagementState state,
            BackpackView bpView, int w, int h) {
        context.renderFrame(g -> {
            drawBackground(g, w, h);
            drawText(g, w);
            drawTreasureChest(g, treasure, w, h);

            bpView.draw(g, hero.backpack());

            for (FloatingItem fi : state.getFloatingItems()) {
                ViewUtils.drawFloatingItem(g, bpView, fi);
            }

            drawButtons(g, w, h);

            var heldItem = state.getHeldItem();
            if (heldItem != null) {
                ViewUtils.drawHeldItem(g, bpView, heldItem,
                        state.getPointerX(), state.getPointerY(), hero.backpack(), state);
            }
        });
    }

    private static void drawBackground(Graphics2D g, int w, int h) {
        var background = App.getBackgrounds().image(backpackhero.model.RoomType.TREASURE.ordinal());
        ViewUtils.drawBackground(g, background, w, h);
    }

    private static void drawText(Graphics2D g, int w) {
        g.setColor(Color.WHITE);
        ViewUtils.drawCenteredString(g, "TREASURE ROOM", w / 2, 30);
        ViewUtils.drawCenteredString(g,
                "Drag items to organize. 'D' or Trash to delete.", w / 2, 50);
    }

    private static void drawTreasureChest(Graphics2D g, List<Equipment> treasure,
            int w, int h) {
        if (treasure.isEmpty()) {
            var emptyBounds = getTreasureItemBounds(w, h, 0);
            g.setColor(new Color(0, 0, 0, 100));
            g.fill(emptyBounds);
            g.setColor(Color.WHITE);
            g.draw(emptyBounds);
            ViewUtils.drawCenteredString(g, "CHEST",
                    (int) emptyBounds.getCenterX(), (int) emptyBounds.y - 10);
            ViewUtils.drawCenteredString(g, "Empty",
                    (int) emptyBounds.getCenterX(),
                    (int) emptyBounds.getCenterY());
            return;
        }

        // Draw all treasure items
        for (int i = 0; i < treasure.size(); i++) {
            var bounds = getTreasureItemBounds(w, h, i);
            g.setColor(new Color(0, 0, 0, 100));
            g.fill(bounds);
            g.setColor(Color.WHITE);
            g.draw(bounds);
            drawTreasureItem(g, treasure.get(i), bounds);
        }
    }

    private static void drawTreasureItem(Graphics2D g, Equipment item,
            Rectangle2D.Float bounds) {
        ViewUtils.drawItemPreview(g, item, (int) bounds.x + 10, (int) bounds.y + 10, PREVIEW_CELL_SIZE);

        g.setColor(Color.WHITE);
        ViewUtils.drawCenteredString(g, item.item().getName(),
                (int) bounds.getCenterX(), (int) bounds.getMaxY() + 15);
    }

    private static void drawButtons(Graphics2D g, int w, int h) {
        ViewUtils.drawButton(g, ViewUtils.getLeaveButton(w, h), "Leave");
        ViewUtils.drawButton(g, ViewUtils.getTrashButton(w, h), "Trash (D)");
    }
}
