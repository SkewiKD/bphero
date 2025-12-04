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
    private static final Color BG_COLOR = new Color(0, 0, 0, 200); // Semi-transparent black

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
        return openInventoryToPlace(context, hero, null);
    }

    public static Result openInventoryToPlace(ApplicationContext context, Hero hero, Equipment itemToPlace) {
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
        while (true) {
            renderInventory(context, hero, layout, state);

            var event = context.pollOrWaitEvent(10);

            if (event instanceof KeyboardEvent ke && ke.action() == KeyboardEvent.Action.KEY_PRESSED) {
                if (ke.key() == KeyboardEvent.Key.Q) {
                    return Result.QUIT;
                }
                if (ke.key() == KeyboardEvent.Key.R) {
                    if (state.heldItem != null && state.heldItem.item().canRotate()) {
                        state.heldItem = state.heldItem.rotate();
                    }
                }
                if (ke.key() == KeyboardEvent.Key.D) {
                    trashHeldItem(state);
                }
            }

            if (event instanceof PointerEvent pe) {
                Result res = handlePointerEvent(hero, layout, state, pe);
                if (res != null)
                    return res;
            }
        }
    }

    private static void renderInventory(ApplicationContext context, Hero hero,
            Layout layout, InventoryState state) {
        Equipment currentHeld = state.heldItem;
        int px = state.pointerX;
        int py = state.pointerY;
        var floatingCopy = List.copyOf(state.floatingItems);
        BackpackView bpView = layout.backpackView();
        int width = layout.screenWidth();
        int height = layout.screenHeight();
        int titleY = layout.titleY();

        context.renderFrame(g -> {
            g.setColor(BG_COLOR);
            g.fill(new Rectangle2D.Float(0, 0, width, height));

            g.setColor(Color.WHITE);
            String title = "INVENTORY";
            int titleW = g.getFontMetrics().stringWidth(title);
            g.drawString(title, (width - titleW) / 2, titleY);

            // Buttons
            drawButton(g, getCloseButton(width, height), "Close");
            drawButton(g, getRotateButton(width, height), "Rotate (R)");
            drawButton(g, getTrashButton(width, height), "Trash (D)");

            bpView.draw(g, hero.backpack());

            for (FloatingItem fi : floatingCopy) {
                drawFloatingItem(g, bpView, fi);
            }

            if (currentHeld != null) {
                drawHeldItem(g, bpView, currentHeld, px, py, hero.backpack());
            }
        });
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
        state.pointerX = pe.location().x();
        state.pointerY = pe.location().y();

        if (pe.action() != PointerEvent.Action.POINTER_DOWN) {
            return null;
        }

        int width = layout.screenWidth();
        int height = layout.screenHeight();
        int x = pe.location().x();
        int y = pe.location().y();

        // Check Buttons
        if (getCloseButton(width, height).contains(x, y)) {
            revalidateFloatingItems(hero.backpack(), state.floatingItems);
            if (state.heldItem == null && state.floatingItems.isEmpty()) {
                return Result.CONTINUE;
            }
        }

        if (getRotateButton(width, height).contains(x, y)) {
            if (state.heldItem != null && state.heldItem.item().canRotate()) {
                state.heldItem = state.heldItem.rotate();
            }
            return null;
        }

        if (getTrashButton(width, height).contains(x, y)) {
            trashHeldItem(state);
            return null;
        }

        BackpackView bpView = layout.backpackView();
        Backpack backpack = hero.backpack();
        if (state.heldItem == null) {
            state.heldItem = tryPickUp(bpView, backpack, state.pointerX, state.pointerY);
            if (state.heldItem == null) {
                state.heldItem = tryPickUpFloating(state.floatingItems, bpView,
                        state.pointerX, state.pointerY);
            }
        } else {
            boolean dropped = tryDrop(bpView, backpack, state.heldItem,
                    state.pointerX, state.pointerY, state.floatingItems);
            if (dropped) {
                state.heldItem = null;
            }
        }

        revalidateFloatingItems(backpack, state.floatingItems);
        return null;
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
                var shape = fi.equipment().getCurrentShape();
                for (var pos : shape.getOccupiedPositions()) {
                    if (fi.row() + pos.row() == row && fi.col() + pos.col() == col) {
                        floatingItems.remove(i);
                        return fi.equipment();
                    }
                }
            }
        } catch (IllegalArgumentException e) {
        }
        return null;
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

            if (row >= 0 && row < backpack.maxRows()
                    && col >= 0 && col < backpack.maxCols()) {
                floatingItems.add(new FloatingItem(item, row, col));
                return true;
            }
        } catch (IllegalArgumentException e) {
        }
        return false;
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

    private static void drawHeldItem(Graphics2D g, BackpackView bpView,
            Equipment item, int x, int y,
            Backpack backpack) {
        int row = -1;
        int col = -1;
        boolean valid = false;

        try {
            row = bpView.rowFromY(y);
            col = bpView.columnFromX(x);
            if (row >= 0 && row < backpack.maxRows()
                    && col >= 0 && col < backpack.maxCols()) {
                valid = backpack.canPlaceEquipment(item, row, col);
            } else {
                row = -1;
                col = -1;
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

        Color baseColor = valid
                ? BackpackView.colorFor(item.item())
                : new Color(255, 0, 0, 150);

        for (var rel : occupied) {
            int cellX = drawX + rel.col() * cellSize;
            int cellY = drawY + rel.row() * cellSize;

            g.setColor(baseColor);
            g.fillRect(cellX, cellY, cellSize - 2, cellSize - 2);

            g.setColor(Color.WHITE);
            g.drawRect(cellX, cellY, cellSize - 2, cellSize - 2);
        }

        if (valid) {
            g.setColor(Color.WHITE);
            g.drawString(item.item().getName(), drawX, drawY - 5);
        }
    }

    private static void trashHeldItem(InventoryState state) {
        if (state.heldItem != null) {
            state.heldItem = null;
        }
    }
}
