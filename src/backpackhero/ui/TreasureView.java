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

public class TreasureView {
    private static final Color BG_COLOR = new Color(100, 80, 20); // gold/brownish
    private static final int PREVIEW_CELL_SIZE = 30;

    // ---------------------------------------------------------------------------
    // Boucle principale
    // ---------------------------------------------------------------------------

    public static Result treasureLoop(ApplicationContext context, Hero hero, Room room) {
        var screenInfo = context.getScreenInfo();

        BackpackView bpView = ViewUtils.createCenteredBackpackView(
                screenInfo.width(), screenInfo.height(), hero.backpack(), 0.45, 20);

        ItemManagementState state = new ItemManagementState();
        List<Equipment> treasure = room.getShopInventory();

        while (true) {
            renderTreasure(context, hero, treasure, state, bpView,
                    screenInfo.width(), screenInfo.height());
            Result res = handleInput(context, hero, treasure, state, bpView,
                    screenInfo.width(), screenInfo.height());
            if (res != null) {
                return res;
            }
        }
    }

    // ---------------------------------------------------------------------------
    // Layout / boutons
    // ---------------------------------------------------------------------------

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
        return new Rectangle2D.Float(width / 2f - 60, 100, 120, 120);
    }

    // ---------------------------------------------------------------------------
    // Input
    // ---------------------------------------------------------------------------

    private static Result handleInput(ApplicationContext context, Hero hero,
            List<Equipment> treasure, ItemManagementState state,
            BackpackView bpView, int width, int height) {
        var event = context.pollOrWaitEvent(10);
        if (event == null)
            return null;

        if (event instanceof KeyboardEvent ke) {
            return handleKeyboard(ke, hero, treasure, state);
        }
        if (event instanceof PointerEvent pe) {
            return handlePointer(hero, treasure, state, bpView, width, height, pe);
        }
        return null;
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
        int x = pe.location().x();
        int y = pe.location().y();

        // Boutons (Leave / Rotate / Trash)
        Result btnRes = handleButtons(hero, treasure, state, width, height, x, y);
        if (btnRes != null || getRotateButton(width, height).contains(x, y)
                || getTrashButton(width, height).contains(x, y)) {
            return btnRes;
        }

        // Interaction coffre / sac
        return handleTreasureInteraction(hero, treasure, state, bpView, width, height, x, y);
    }

    private static Result handleButtons(Hero hero, List<Equipment> treasure,
            ItemManagementState state, int w, int h, int x, int y) {
        if (getLeaveButton(w, h).contains(x, y)) {
            cancelHeldItem(hero, treasure, state);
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

    private static Result handleTreasureInteraction(Hero hero, List<Equipment> treasure,
            ItemManagementState state, BackpackView bpView,
            int w, int h, int x, int y) {
        if (state.getHeldItem() == null) {
            return tryPickUp(hero, treasure, state, bpView, w, h, x, y);
        }
        return tryPlace(hero, treasure, state, bpView, w, h, x, y);
    }

    // ---------------------------------------------------------------------------
    // Pick up / place
    // ---------------------------------------------------------------------------

    private static Result tryPickUp(Hero hero, List<Equipment> treasure,
            ItemManagementState state, BackpackView bpView,
            int w, int h, int x, int y) {
        // Prendre dans le coffre
        if (!treasure.isEmpty() && getTreasureItemBounds(w, h).contains(x, y)) {
            state.setHeldItem(treasure.remove(0));
            state.setHeldItemFromExternal(true);
            return null;
        }
        // Prendre dans le sac
        Equipment fromBp = ViewUtils.tryPickUpFromBackpack(bpView, hero.backpack(), x, y, state);
        if (fromBp != null) {
            state.setHeldItem(fromBp);
            return null;
        }

        // Prendre un item flottant
        Equipment fromFloating = ViewUtils.tryPickUpFloating(bpView, state, x, y);
        if (fromFloating != null) {
            state.setHeldItem(fromFloating);
            return null;
        }

        return null;
    }

    private static Result tryPlace(Hero hero, List<Equipment> treasure,
            ItemManagementState state, BackpackView bpView,
            int w, int h, int x, int y) {
        // Essayer de drop dans le sac (ou en flottant)
        boolean dropped = ViewUtils.tryDrop(bpView, hero.backpack(), state.getHeldItem(),
                x, y, state.getFloatingItems());
        if (dropped) {
            state.clearHeldItem();
        } else {
            // Si on lâche sur le coffre et que l'item vient du coffre, on le remet dedans
            if (getTreasureItemBounds(w, h).contains(x, y)
                    && state.isHeldItemFromExternal() && treasure.isEmpty()) {
                treasure.add(state.getHeldItem());
                state.clearHeldItem();
            }
        }

        ViewUtils.revalidateFloatingItems(hero.backpack(), state.getFloatingItems());
        return null;
    }

    // ---------------------------------------------------------------------------
    // Annulation
    // ---------------------------------------------------------------------------

    private static void cancelHeldItem(Hero hero, List<Equipment> treasure,
            ItemManagementState state) {
        if (state.getHeldItem() == null)
            return;

        if (state.isHeldItemFromExternal()) {
            // Retour au coffre
            treasure.add(0, state.getHeldItem());
        } else {
            // Retour à la position d'origine dans le sac (ou flottant si bloqué)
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

    private static void renderTreasure(ApplicationContext context, Hero hero,
            List<Equipment> treasure, ItemManagementState state,
            BackpackView bpView, int w, int h) {
        context.renderFrame(g -> {
            drawBackground(g, w, h);
            drawText(g, w);
            drawTreasureChest(g, treasure, w, h);

            bpView.draw(g, hero.backpack());

            // Items flottants
            for (FloatingItem fi : state.getFloatingItems()) {
                ViewUtils.drawFloatingItem(g, bpView, fi);
            }

            drawButtons(g, w, h);

            // Item tenu (avec snap comme InventoryView)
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

    private static void drawText(Graphics2D g, int w) {
        g.setColor(Color.WHITE);
        ViewUtils.drawCenteredString(g, "TREASURE ROOM", w / 2, 30);
        ViewUtils.drawCenteredString(g,
                "Drag items to organize. 'D' or Trash to delete.", w / 2, 50);
    }

    private static void drawTreasureChest(Graphics2D g, List<Equipment> treasure,
            int w, int h) {
        var treasureBounds = getTreasureItemBounds(w, h);
        g.setColor(new Color(0, 0, 0, 100));
        g.fill(treasureBounds);
        g.setColor(Color.WHITE);
        g.draw(treasureBounds);

        ViewUtils.drawCenteredString(g, "CHEST",
                (int) treasureBounds.getCenterX(), (int) treasureBounds.y - 10);

        if (!treasure.isEmpty()) {
            drawTreasureItem(g, treasure.get(0), treasureBounds);
        } else {
            ViewUtils.drawCenteredString(g, "Empty",
                    (int) treasureBounds.getCenterX(),
                    (int) treasureBounds.getCenterY());
        }
    }

    private static void drawTreasureItem(Graphics2D g, Equipment item,
            Rectangle2D.Float bounds) {
        drawItemPreview(g, item,
                (int) bounds.x + 10, (int) bounds.y + 10);
        ViewUtils.drawCenteredString(g, item.item().getName(),
                (int) bounds.getCenterX(), (int) bounds.getMaxY() + 15);
    }

    private static void drawButtons(Graphics2D g, int w, int h) {
        ViewUtils.drawButton(g, getLeaveButton(w, h), "Leave");
        ViewUtils.drawButton(g, getRotateButton(w, h), "Rotate (R)");
        ViewUtils.drawButton(g, getTrashButton(w, h), "Trash (D)");
    }

    private static void drawItemPreview(Graphics2D g, Equipment eq, int x, int y) {
        var shape = eq.getCurrentShape();
        g.setColor(BackpackView.colorFor(eq.item()));
        for (var pos : shape.getOccupiedPositions()) {
            int cellX = x + pos.col() * PREVIEW_CELL_SIZE;
            int cellY = y + pos.row() * PREVIEW_CELL_SIZE;
            g.fillRect(cellX, cellY, PREVIEW_CELL_SIZE - 2, PREVIEW_CELL_SIZE - 2);
            g.setColor(Color.WHITE);
            g.drawRect(cellX, cellY, PREVIEW_CELL_SIZE - 2, PREVIEW_CELL_SIZE - 2);
            g.setColor(BackpackView.colorFor(eq.item()));
        }
    }
}
