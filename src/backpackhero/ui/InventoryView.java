package backpackhero.ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.Objects;

import com.github.forax.zen.ApplicationContext;
import com.github.forax.zen.KeyboardEvent;
import com.github.forax.zen.PointerEvent;

import backpackhero.model.Backpack;
import backpackhero.model.Hero;
import backpackhero.model.item.Curse;
import backpackhero.model.item.Equipment;

/**
 * Full-screen inventory management overlay.
 * Allows the hero to reorganize items outside of combat.
 * Supports pickup, drop, rotation, trash, and floating items.
 */
public final class InventoryView {

    /**
     * Layout configuration for the inventory screen.
     *
     * @param screenWidth  screen width in pixels
     * @param screenHeight screen height in pixels
     * @param titleY       y-coordinate for title text
     * @param backpackView centered BackpackView instance
     */
    private record Layout(int screenWidth, int screenHeight, int titleY, BackpackView backpackView) {
    }

    /**
     * Opens the inventory screen for item management.
     * Handles item pickup, drop, rotation, and trashing.
     *
     * @param context Zen5 application context
     * @param hero    the hero whose backpack to display
     * @return Result indicating navigation intent (CONTINUE to close, QUIT to exit
     *         game)
     */
    public static Result openInventory(ApplicationContext context, Hero hero) {
        Objects.requireNonNull(context, "context");
        Objects.requireNonNull(hero, "hero");
        var layout = createLayout(context, hero);
        var state = new ItemManagementState();
        var backpack = hero.backpack();

        Result result = inventoryLoop(context, hero, layout, state);
        backpack.applyPassivesTo(hero);
        return result;
    }

    /**
     * Opens the inventory in curse removal mode.
     * Clicking on a curse removes it and deducts gold.
     * Player can remove multiple curses if they have enough gold.
     *
     * @param context   Zen5 application context
     * @param hero      the hero whose backpack to display
     * @param curseCost gold cost per curse removal
     */
    public static void openCurseRemovalMode(ApplicationContext context, Hero hero, int curseCost) {
        Objects.requireNonNull(context, "context");
        Objects.requireNonNull(hero, "hero");
        var layout = createLayout(context, hero);
        curseRemovalLoop(context, hero, layout, curseCost);
    }

    private static void curseRemovalLoop(ApplicationContext context, Hero hero,
            Layout layout, int curseCost) {
        while (true) {
            renderCurseRemoval(context, hero, layout, curseCost);

            var event = context.pollOrWaitEvent(10);

            switch (event) {
                case null -> {
                }
                case PointerEvent pe -> {
                    if (pe.action() == PointerEvent.Action.POINTER_DOWN) {
                        if (handleCurseRemovalClick(hero, layout, pe, curseCost)) {
                            return;
                        }
                    }
                }
                case KeyboardEvent ke -> {
                    if (ke.action() == KeyboardEvent.Action.KEY_PRESSED) {
                        if (ke.key() == KeyboardEvent.Key.I || ke.key() == KeyboardEvent.Key.Q) {
                            return;
                        }
                    }
                }
                default -> {
                }
            }
        }
    }

    private static void renderCurseRemoval(ApplicationContext context, Hero hero,
            Layout layout, int curseCost) {
        BackpackView bpView = layout.backpackView();
        int width = layout.screenWidth();
        int height = layout.screenHeight();
        int titleY = layout.titleY();

        context.renderFrame(g -> {
            var bg = App.getBackgrounds().image(backpackhero.model.RoomType.HEALER.ordinal());
            ViewUtils.drawBackground(g, bg, width, height);
            g.setColor(Color.WHITE);
            String title = "CURSE REMOVAL - Click a curse to remove it (" + curseCost + " Gold each)";
            int titleW = g.getFontMetrics().stringWidth(title);
            g.drawString(title, (width - titleW) / 2, titleY);

            String goldInfo = "Your Gold: " + hero.backpack().getGoldAmount();
            int goldW = g.getFontMetrics().stringWidth(goldInfo);
            g.drawString(goldInfo, (width - goldW) / 2, titleY + 20);

            bpView.draw(g, hero.backpack());

            ViewUtils.drawButton(g, ViewUtils.getLeaveButton(width, height), "Close (I)");
        });
    }

    private static boolean handleCurseRemovalClick(Hero hero, Layout layout,
            PointerEvent pe, int curseCost) {
        int x = pe.location().x();
        int y = pe.location().y();
        int width = layout.screenWidth();
        int height = layout.screenHeight();

        if (ViewUtils.getLeaveButton(width, height).contains(x, y)) {
            return true;
        }
        BackpackView bpView = layout.backpackView();
        Backpack backpack = hero.backpack();
        if (x >= bpView.xOrigin() && x < bpView.xOrigin() + bpView.width()
                && y >= bpView.yOrigin() && y < bpView.yOrigin() + bpView.height()) {
            try {
                int col = bpView.columnFromX(x);
                int row = bpView.rowFromY(y);
                Equipment eq = backpack.equipmentAt(row, col);

                if (eq != null) {
                    switch (eq.item()) {
                        case Curse _ -> {
                            if (backpack.payGold(curseCost)) {
                                backpack.removeEquipment(eq);
                            }
                        }
                        default -> {
                        }
                    }
                }
            } catch (IllegalArgumentException e) {
            }
        }
        return false;
    }

    private static Layout createLayout(ApplicationContext context, Hero hero) {
        var screen = context.getScreenInfo();
        int width = screen.width();
        int height = screen.height();

        int bpHeight = height / 2;
        int bpWidth = width / 2;
        int bpX = (width - bpWidth) / 2;
        int bpY = (height - bpHeight) / 2;

        BackpackView bpView = BackpackView.initBackpackGraphics(bpX, bpY, bpHeight, hero.backpack());
        int titleY = bpY - 50;

        return new Layout(width, height, titleY, bpView);
    }

    private static Result inventoryLoop(ApplicationContext context, Hero hero,
            Layout layout, ItemManagementState state) {
        while (true) {
            renderInventory(context, hero, layout, state);

            var event = context.pollOrWaitEvent(10);

            switch (event) {
                case null -> {
                }
                case PointerEvent pe -> {
                    if (handlePointerEvent(hero, layout, state, pe)) {
                        return Result.CONTINUE;
                    }
                }
                case KeyboardEvent ke -> {
                    if (ke.action() == KeyboardEvent.Action.KEY_PRESSED) {
                        Result result = handleKeyEvent(hero, state, ke);
                        if (result != null) {
                            return result;
                        }
                    }
                }
                default -> {
                }
            }
        }
    }

    private static void renderInventory(ApplicationContext context, Hero hero,
            Layout layout, ItemManagementState state) {
        Equipment currentHeld = state.getHeldItem();
        int px = state.getPointerX();
        int py = state.getPointerY();
        var floatingItems = state.getFloatingItems();
        BackpackView bpView = layout.backpackView();
        int width = layout.screenWidth();
        int height = layout.screenHeight();
        int titleY = layout.titleY();

        context.renderFrame(g -> {
            var corridorBackground = App.getBackgrounds().image(backpackhero.model.RoomType.CORRIDOR.ordinal());
            ViewUtils.drawBackground(g, corridorBackground, width, height);
            g.setColor(Color.WHITE);
            String title = "INVENTORY (Press I to close, R to rotate an item, D to drop it)";
            int titleW = g.getFontMetrics().stringWidth(title);
            g.drawString(title, (width - titleW) / 2, titleY);

            bpView.draw(g, hero.backpack());

            for (FloatingItem fi : floatingItems) {
                ViewUtils.drawFloatingItem(g, bpView, fi);
            }

            drawButtons(g, width, height);

            if (currentHeld != null) {
                ViewUtils.drawHeldItem(g, bpView, currentHeld, px, py, hero.backpack(), state);
            }
        });
    }

    private static void drawButtons(Graphics2D g, int width, int height) {
        ViewUtils.drawButton(g, ViewUtils.getLeaveButton(width, height), "Close (I)");
        ViewUtils.drawButton(g, ViewUtils.getTrashButton(width, height), "Trash (D)");
    }

    private static boolean handlePointerEvent(Hero hero, Layout layout,
            ItemManagementState state, PointerEvent pe) {
        state.setPointerPosition(pe.location().x(), pe.location().y());

        if (pe.action() != PointerEvent.Action.POINTER_DOWN) {
            return false;
        }

        int width = layout.screenWidth();
        int height = layout.screenHeight();
        int x = pe.location().x();
        int y = pe.location().y();

        if (ViewUtils.getLeaveButton(width, height).contains(x, y)) {
            ViewUtils.revalidateFloatingItems(hero.backpack(), state.getFloatingItems());
            if (state.getHeldItem() == null && state.getFloatingItems().isEmpty()) {
                return true;
            }
            return false;
        }

        if (ViewUtils.getTrashButton(width, height).contains(x, y)) {
            ViewUtils.trashHeldItem(state);
            return false;
        }

        BackpackView bpView = layout.backpackView();
        Backpack backpack = hero.backpack();
        if (state.getHeldItem() == null) {
            Equipment fromFloating = ViewUtils.tryPickUpFloating(bpView, state, x, y);
            if (fromFloating != null) {
                state.setHeldItem(fromFloating);
            } else {
                Equipment fromBp = ViewUtils.tryPickUpFromBackpack(bpView, backpack, x, y, state);
                if (fromBp != null) {
                    state.setHeldItem(fromBp);
                }
            }
        } else {
            boolean dropped = ViewUtils.tryDrop(bpView, backpack, state.getHeldItem(),
                    x, y, state.getFloatingItems(), state);
            if (dropped) {
                state.clearHeldItem();
            }
        }

        ViewUtils.revalidateFloatingItems(backpack, state.getFloatingItems());
        return false;
    }

    private static Result handleKeyEvent(Hero hero, ItemManagementState state,
            KeyboardEvent ke) {
        if (ke.key() == KeyboardEvent.Key.Q) {
            return Result.QUIT;
        }

        if (ke.key() == KeyboardEvent.Key.I) {
            ViewUtils.revalidateFloatingItems(hero.backpack(), state.getFloatingItems());
            if (state.getHeldItem() == null && state.getFloatingItems().isEmpty()) {
                return Result.CONTINUE;
            }
        }

        if (ke.key() == KeyboardEvent.Key.R) {
            ViewUtils.rotateHeldItem(state);
        }

        if (ke.key() == KeyboardEvent.Key.D) {
            ViewUtils.trashHeldItem(state);
        }

        return null;
    }
}
