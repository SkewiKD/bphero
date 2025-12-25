package backpackhero.ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.Objects;

import com.github.forax.zen.ApplicationContext;
import com.github.forax.zen.KeyboardEvent;
import com.github.forax.zen.PointerEvent;

import backpackhero.model.Hero;
import backpackhero.model.item.Curse;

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

        var result = inventoryLoop(context, hero, layout, state);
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
        var bpView = layout.backpackView();
        var width = layout.screenWidth();
        var height = layout.screenHeight();
        var titleY = layout.titleY();

        context.renderFrame(g -> {
            var bg = App.getBackgrounds().image(backpackhero.model.RoomType.HEALER.ordinal());
            ViewUtils.drawBackground(g, bg, width, height);
            g.setColor(Color.WHITE);
            var title = "CURSE REMOVAL - Click a curse to remove it (" + curseCost + " Gold each)";
            var titleW = g.getFontMetrics().stringWidth(title);
            g.drawString(title, (width - titleW) / 2, titleY);

            var goldInfo = "Your Gold: " + hero.backpack().getGoldAmount();
            var goldW = g.getFontMetrics().stringWidth(goldInfo);
            g.drawString(goldInfo, (width - goldW) / 2, titleY + 20);

            bpView.draw(g, hero.backpack());

            ViewUtils.drawButton(g, ViewUtils.getLeaveButton(width, height), "Close (I)");
        });
    }

    private static boolean handleCurseRemovalClick(Hero hero, Layout layout,
            PointerEvent pe, int curseCost) {
        var x = pe.location().x();
        var y = pe.location().y();
        var width = layout.screenWidth();
        var height = layout.screenHeight();

        if (ViewUtils.getLeaveButton(width, height).contains(x, y)) {
            return true;
        }
        var bpView = layout.backpackView();
        var backpack = hero.backpack();
        if (x >= bpView.xOrigin() && x < bpView.xOrigin() + bpView.width()
                && y >= bpView.yOrigin() && y < bpView.yOrigin() + bpView.height()) {
            try {
                var col = bpView.columnFromX(x);
                var row = bpView.rowFromY(y);
                var eq = backpack.equipmentAt(row, col);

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
        var width = screen.width();
        var height = screen.height();

        var bpHeight = height / 2;
        var bpWidth = width / 2;
        var bpX = (width - bpWidth) / 2;
        var bpY = (height - bpHeight) / 2;

        var bpView = BackpackView.initBackpackGraphics(bpX, bpY, bpHeight, hero.backpack());
        var titleY = bpY - 50;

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
                        var result = handleKeyEvent(hero, state, ke);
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
        var currentHeld = state.getHeldItem();
        var px = state.getPointerX();
        var py = state.getPointerY();
        var floatingItems = state.getFloatingItems();
        var bpView = layout.backpackView();
        var width = layout.screenWidth();
        var height = layout.screenHeight();
        var titleY = layout.titleY();

        context.renderFrame(g -> {
            var corridorBackground = App.getBackgrounds().image(backpackhero.model.RoomType.CORRIDOR.ordinal());
            ViewUtils.drawBackground(g, corridorBackground, width, height);
            g.setColor(Color.WHITE);
            var title = "INVENTORY (Press I to close, R to rotate an item, D to drop it)";
            var titleW = g.getFontMetrics().stringWidth(title);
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

        var width = layout.screenWidth();
        var height = layout.screenHeight();
        var x = pe.location().x();
        var y = pe.location().y();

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

        var bpView = layout.backpackView();
        var backpack = hero.backpack();
        if (state.getHeldItem() == null) {
            var fromFloating = ViewUtils.tryPickUpFloating(bpView, state, x, y);
            if (fromFloating != null) {
                state.setHeldItem(fromFloating);
            } else {
                var fromBp = ViewUtils.tryPickUpFromBackpack(bpView, backpack, x, y, state);
                if (fromBp != null) {
                    state.setHeldItem(fromBp);
                }
            }
        } else {
            var dropped = ViewUtils.tryDrop(bpView, backpack, state.getHeldItem(),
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
