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
import backpackhero.model.item.Equipment;

public final class InventoryView {
    private static final Color BG_COLOR = new Color(0, 0, 0, 200); // semi-transparent black

    private record FloatingItem(Equipment equipment, int row, int col) {
    }

    private record Layout(int screenWidth, int screenHeight, int titleY, BackpackView backpackView) {
    }

    private static final class InventoryState {
        Equipment heldItem;
        int pointerX;
        int pointerY;
        final List<FloatingItem> floatingItems = new ArrayList<>();
    }

    private InventoryView() {
    }

    public static Result openInventory(ApplicationContext context, Hero hero) {
        // opens the inventory interface
        return openInventoryToPlace(context, hero, null);
    }

    public static Result openInventoryToPlace(ApplicationContext context, Hero hero, Equipment itemToPlace) {
        // opens inventory to place a specific item
        var layout = createLayout(context, hero);
        var state = new InventoryState();
        state.heldItem = itemToPlace;
        return inventoryLoop(context, hero, layout, state, itemToPlace);
    }

    private static Layout createLayout(ApplicationContext context, Hero hero) {
        var screen = context.getScreenInfo();
        int width = screen.width();
        int height = screen.height();

        int bpHeight = (int) (Math.min(width, height) * 0.5);
        var tempView = BackpackView.initBackpackGraphics(0, 0, bpHeight, hero.backpack());
        int bpWidth = tempView.width();
        int bpX = (width - bpWidth) / 2;
        int bpY = (height - bpHeight) / 2;

        BackpackView bpView = BackpackView.initBackpackGraphics(bpX, bpY, bpHeight, hero.backpack());
        int titleY = bpY - 30;

        return new Layout(width, height, titleY, bpView);
    }

    private static Rectangle2D.Float getCloseButton(int width, int height) {
        return new Rectangle2D.Float(width - 120, 20, 100, 40);
    }

    private static Rectangle2D.Float getRotateButton(int width, int height) {
        return new Rectangle2D.Float(width - 120, 70, 100, 40);
    }

    private static Rectangle2D.Float getTrashButton(int width, int height) {
        return new Rectangle2D.Float(width - 120, 120, 100, 40);
    }

    private static Result inventoryLoop(ApplicationContext context, Hero hero,
            Layout layout, InventoryState state, Equipment originalItem) {
        // main loop for inventory management
        while (true) {
            renderInventory(context, hero, layout, state);
            var event = context.pollOrWaitEvent(10);
            if (event instanceof KeyboardEvent ke) {
                Result res = handleKeyboard(ke, state);
                if (res != null)
                    return res;
            }
            if (event instanceof PointerEvent pe) {
                Result res = handlePointerEvent(hero, layout, state, pe);
                if (res != null)
                    return res;
            }
        }
    }

    private static Result handleKeyboard(KeyboardEvent ke, InventoryState state) {
        // handles keyboard input
        if (ke.action() != KeyboardEvent.Action.KEY_PRESSED)
            return null;
        if (ke.key() == KeyboardEvent.Key.Q)
            return Result.QUIT;
        if (ke.key() == KeyboardEvent.Key.R)
            rotateItem(state);
        if (ke.key() == KeyboardEvent.Key.D)
            trashHeldItem(state);
        return null;
    }

    private static void rotateItem(InventoryState state) {
        if (state.heldItem != null && state.heldItem.item().canRotate()) {
            state.heldItem = state.heldItem.rotate();
        }
    }

    private static void renderInventory(ApplicationContext context, Hero hero,
            Layout layout, InventoryState state) {
        // renders the inventory screen
        context.renderFrame(g -> {
            drawBackground(g, layout);
            drawButtons(g, layout.screenWidth(), layout.screenHeight());
            layout.backpackView().draw(g, hero.backpack());
            drawFloatingItems(g, layout.backpackView(), state.floatingItems);
            if (state.heldItem != null) {
                drawHeldItem(g, layout.backpackView(), state.heldItem, state.pointerX, state.pointerY, hero.backpack());
            }
        });
    }

    private static void drawBackground(Graphics2D g, Layout layout) {
        g.setColor(BG_COLOR);
        g.fill(new Rectangle2D.Float(0, 0, layout.screenWidth(), layout.screenHeight()));
        g.setColor(Color.WHITE);
        String title = "INVENTORY";
        int titleW = g.getFontMetrics().stringWidth(title);
        g.drawString(title, (layout.screenWidth() - titleW) / 2, layout.titleY());
    }

    private static void drawButtons(Graphics2D g, int w, int h) {
        drawButton(g, getCloseButton(w, h), "Close");
        drawButton(g, getRotateButton(w, h), "Rotate (R)");
        drawButton(g, getTrashButton(w, h), "Trash (D)");
    }

    private static void drawFloatingItems(Graphics2D g, BackpackView bpView, List<FloatingItem> items) {
        for (FloatingItem fi : items) {
            drawFloatingItem(g, bpView, fi);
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

    private static Result handlePointerEvent(Hero hero, Layout layout,
            InventoryState state, PointerEvent pe) {
        // handles mouse input
        state.pointerX = pe.location().x();
        state.pointerY = pe.location().y();
        if (pe.action() != PointerEvent.Action.POINTER_DOWN)
            return null;

        int x = pe.location().x();
        int y = pe.location().y();
        int w = layout.screenWidth();
        int h = layout.screenHeight();

        Result btnRes = handleButtons(hero, state, x, y, w, h);
        if (btnRes != null || getRotateButton(w, h).contains(x, y) || getTrashButton(w, h).contains(x, y))
            return btnRes;

        handleItemInteraction(hero, layout.backpackView(), state, x, y);
        revalidateFloatingItems(hero.backpack(), state.floatingItems);
        return null;
    }

    private static Result handleButtons(Hero hero, InventoryState state, int x, int y, int w, int h) {
        if (getCloseButton(w, h).contains(x, y)) {
            revalidateFloatingItems(hero.backpack(), state.floatingItems);
            if (state.heldItem == null && state.floatingItems.isEmpty())
                return Result.CONTINUE;
        }
        if (getRotateButton(w, h).contains(x, y))
            rotateItem(state);
        if (getTrashButton(w, h).contains(x, y))
            trashHeldItem(state);
        return null;
    }

    private static void handleItemInteraction(Hero hero, BackpackView bpView, InventoryState state, int x, int y) {
        // handles picking up or dropping items
        if (state.heldItem == null) {
            state.heldItem = tryPickUp(bpView, hero.backpack(), x, y);
            if (state.heldItem == null) {
                state.heldItem = tryPickUpFloating(state.floatingItems, bpView, x, y);
            }
        } else {
            if (tryDrop(bpView, hero.backpack(), state.heldItem, x, y, state.floatingItems)) {
                state.heldItem = null;
            }
        }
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

    private static Equipment tryPickUp(BackpackView bpView, Backpack backpack, int x, int y) {
        try {
            int row = bpView.rowFromY(y);
            int col = bpView.columnFromX(x);
            Equipment eq = backpack.equipmentAt(row, col);
            if (eq != null) {
                backpack.removeEquipment(eq);
                return eq;
            }
        } catch (IllegalArgumentException e) {
        }
        return null;
    }

    private static Equipment tryPickUpFloating(List<FloatingItem> floatingItems,
            BackpackView bpView, int x, int y) {
        try {
            int row = bpView.rowFromY(y);
            int col = bpView.columnFromX(x);
            for (int i = 0; i < floatingItems.size(); i++) {
                FloatingItem fi = floatingItems.get(i);
                if (isClickOnFloatingItem(fi, row, col)) {
                    floatingItems.remove(i);
                    return fi.equipment();
                }
            }
        } catch (IllegalArgumentException e) {
        }
        return null;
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

    private static boolean tryDrop(BackpackView bpView, Backpack backpack,
            Equipment item, int x, int y,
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
        return row >= 0 && row < backpack.maxRows()
                && col >= 0 && col < backpack.maxCols();
    }

    private static void drawFloatingItem(Graphics2D g, BackpackView bpView, FloatingItem fi) {
        int drawX = bpView.xFromColumn(fi.col());
        int drawY = bpView.yFromRow(fi.row());
        drawItemShape(g, bpView, fi.equipment(), drawX, drawY, false);
    }

    private static void drawHeldItem(Graphics2D g, BackpackView bpView,
            Equipment item, int x, int y,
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
        if (valid) {
            g.setColor(Color.WHITE);
            g.drawString(item.item().getName(), drawX, drawY - 5);
        }
    }

    private static boolean isValidDrop(BackpackView bpView, Backpack backpack, Equipment item, int x, int y) {
        try {
            int row = bpView.rowFromY(y);
            int col = bpView.columnFromX(x);
            return isValidGridPos(backpack, row, col)
                    && backpack.canPlaceEquipment(item, row, col);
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

    private static void trashHeldItem(InventoryState state) {
        if (state.heldItem != null) {
            state.heldItem = null;
        }
    }
}
