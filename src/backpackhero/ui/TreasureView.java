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
    private static final Color BG_COLOR = new Color(100, 80, 20); // gold/brownish
    private static final int PREVIEW_CELL_SIZE = 30;

    // État de l'écran Trésor
    private static final class TreasureState {
        Equipment heldItem;
        boolean heldItemFromTreasure; // true si l'item vient du coffre
        int originalRow; // si l'item vient du sac
        int originalCol;

        int pointerX;
        int pointerY;
        final List<FloatingItem> floatingItems = new ArrayList<>();
    }

    // ---------------------------------------------------------------------------
    // Boucle principale
    // ---------------------------------------------------------------------------

    public static Result treasureLoop(ApplicationContext context, Hero hero, Room room) {
        var screenInfo = context.getScreenInfo();

        BackpackView bpView = ViewUtils.createCenteredBackpackView(
                screenInfo.width(), screenInfo.height(), hero.backpack(), 0.45, 20);

        TreasureState state = new TreasureState();
        // sémantiquement ça devrait être getTreasureInventory(), mais on garde ta
        // méthode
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
            List<Equipment> treasure, TreasureState state,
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
            List<Equipment> treasure, TreasureState state) {
        if (ke.action() != KeyboardEvent.Action.KEY_PRESSED)
            return null;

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
        return null;
    }

    private static Result handlePointer(Hero hero, List<Equipment> treasure,
            TreasureState state, BackpackView bpView,
            int width, int height, PointerEvent pe) {
        state.pointerX = pe.location().x();
        state.pointerY = pe.location().y();

        if (pe.action() == PointerEvent.Action.POINTER_DOWN) {
            return handleClick(hero, treasure, state, bpView, width, height, pe);
        }
        return null;
    }

    private static Result handleClick(Hero hero, List<Equipment> treasure,
            TreasureState state, BackpackView bpView,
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
            TreasureState state, int w, int h, int x, int y) {
        if (getLeaveButton(w, h).contains(x, y)) {
            // On remet ce qu'on tient + revalidation flottants.
            cancelHeldItem(hero, treasure, state);
            ViewUtils.revalidateFloatingItems(hero.backpack(), state.floatingItems);
            // On ne quitte le trésor que si tout est clean (comme InventoryView sur I)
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

    private static Result handleTreasureInteraction(Hero hero, List<Equipment> treasure,
            TreasureState state, BackpackView bpView,
            int w, int h, int x, int y) {
        if (state.heldItem == null) {
            return tryPickUp(hero, treasure, state, bpView, w, h, x, y);
        }
        return tryPlace(hero, treasure, state, bpView, w, h, x, y);
    }

    // ---------------------------------------------------------------------------
    // Pick up / place
    // ---------------------------------------------------------------------------

    private static Result tryPickUp(Hero hero, List<Equipment> treasure,
            TreasureState state, BackpackView bpView,
            int w, int h, int x, int y) {
        // Prendre dans le coffre
        if (!treasure.isEmpty() && getTreasureItemBounds(w, h).contains(x, y)) {
            state.heldItem = treasure.remove(0);
            state.heldItemFromTreasure = true;
            return null;
        }
        // Prendre dans le sac
        if (tryPickUpFromBackpack(state, bpView, hero.backpack(), x, y))
            return null;

        // Prendre un item flottant
        if (tryPickUpFloating(state, bpView, x, y))
            return null;

        return null;
    }

    private static Result tryPlace(Hero hero, List<Equipment> treasure,
            TreasureState state, BackpackView bpView,
            int w, int h, int x, int y) {
        // Essayer de drop dans le sac (ou en flottant)
        boolean dropped = ViewUtils.tryDrop(bpView, hero.backpack(), state.heldItem,
                x, y, state.floatingItems);
        if (dropped) {
            state.heldItem = null;
        } else {
            // Si on lâche sur le coffre et que l'item vient du coffre, on le remet dedans
            if (getTreasureItemBounds(w, h).contains(x, y)
                    && state.heldItemFromTreasure && treasure.isEmpty()) {
                treasure.add(state.heldItem);
                state.heldItem = null;
            }
        }

        ViewUtils.revalidateFloatingItems(hero.backpack(), state.floatingItems);
        return null;
    }

    private static boolean tryPickUpFromBackpack(TreasureState state, BackpackView bpView,
            Backpack backpack, int x, int y) {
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
            // hors sac
        }
        return false;
    }

    private static boolean tryPickUpFloating(TreasureState state, BackpackView bpView,
            int x, int y) {
        try {
            int row = bpView.rowFromY(y);
            int col = bpView.columnFromX(x);
            for (int i = 0; i < state.floatingItems.size(); i++) {
                FloatingItem fi = state.floatingItems.get(i);
                if (fi.containsClick(row, col)) {
                    state.originalRow = fi.row();
                    state.originalCol = fi.col();
                    state.heldItemFromTreasure = false;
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
    // Annulation / rotation / trash
    // ---------------------------------------------------------------------------

    private static void rotateHeldItem(TreasureState state) {
        if (state.heldItem != null && state.heldItem.item().canRotate()) {
            state.heldItem = state.heldItem.rotate();
        }
    }

    private static void trashHeldItem(TreasureState state) {
        if (state.heldItem != null) {
            state.heldItem = null;
        }
    }

    private static void cancelHeldItem(Hero hero, List<Equipment> treasure,
            TreasureState state) {
        if (state.heldItem == null)
            return;

        if (state.heldItemFromTreasure) {
            // Retour au coffre
            treasure.add(0, state.heldItem);
        } else {
            // Retour à la position d'origine dans le sac (ou flottant si bloqué)
            if (hero.backpack().canPlaceEquipment(state.heldItem,
                    state.originalRow, state.originalCol)) {
                hero.backpack().addEquipment(state.heldItem,
                        state.originalRow, state.originalCol);
            } else {
                state.floatingItems.add(
                        new FloatingItem(state.heldItem, state.originalRow, state.originalCol));
            }
        }
        state.heldItem = null;
    }

    // ---------------------------------------------------------------------------
    // Rendu
    // ---------------------------------------------------------------------------

    private static void renderTreasure(ApplicationContext context, Hero hero,
            List<Equipment> treasure, TreasureState state,
            BackpackView bpView, int w, int h) {
        context.renderFrame(g -> {
            drawBackground(g, w, h);
            drawText(g, w);
            drawTreasureChest(g, treasure, w, h);

            bpView.draw(g, hero.backpack());

            // Items flottants
            for (FloatingItem fi : state.floatingItems) {
                ViewUtils.drawFloatingItem(g, bpView, fi);
            }

            drawButtons(g, w, h);

            // Item tenu (avec snap comme InventoryView)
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
        // Snap sur la grille si on est dans le sac (exactement comme InventoryView)
        if (row != -1 && col != -1) {
            drawX = bpView.xFromColumn(col);
            drawY = bpView.yFromRow(row);
        }

        ViewUtils.drawItemShape(g, bpView, item, drawX, drawY, valid);
    }
}
