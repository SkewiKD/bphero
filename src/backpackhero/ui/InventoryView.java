package backpackhero.ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.Objects;

import com.github.forax.zen.ApplicationContext;
import com.github.forax.zen.KeyboardEvent;
import com.github.forax.zen.PointerEvent;

import backpackhero.model.Backpack;
import backpackhero.model.Hero;
import backpackhero.model.item.Equipment;

/**
 * Full-screen inventory management overlay.
 * Allows the hero to reorganize items outside of combat.
 * Supports pickup, drop, rotation, trash, and floating items.
 * Can also display loot items (e.g., combat drops) that need placement.
 */
public final class InventoryView {
    private static final Color BG_COLOR = new Color(0, 0, 0, 200);

    /**
     * layout configuration for the inventory screen.
     *
     * @param screenWidth  screen width in pixels
     * @param screenHeight screen height in pixels
     * @param titleY       y-coordinate for title text
     * @param backpackView centered BackpackView instance
     */
    private record Layout(int screenWidth, int screenHeight, int titleY, BackpackView backpackView) {
    }

    /**
     * Opens the inventory screen and blocks until closed.
     * If {@code loot} is provided, it appears as a floating item that must
     * be placed before leaving. Used for combat drops.
     *
     * @param context     Zen5 application context
     * @param hero        the hero whose backpack to display
     * @param loot        optional item to place as floating (null for normal
     *                    inventory)
     * @param lootMessage optional message displayed when loot is present
     * @return Result indicating navigation intent (CONTINUE to close, QUIT to exit
     *         game)
     */
    public static Result openInventory(ApplicationContext context, Hero hero,
            Equipment loot, String lootMessage) {
        Objects.requireNonNull(context, "context");
        Objects.requireNonNull(hero, "hero");
        var layout = createLayout(context, hero);
        var state = new ItemManagementState();
        var backpack = hero.backpack();

        if (loot != null) {
            int centerRow = backpack.maxRows() / 2;
            int centerCol = backpack.maxCols() / 2;
            state.getFloatingItems().add(new FloatingItem(loot, centerRow, centerCol));
        }

        Result result = inventoryLoop(context, hero, layout, state, lootMessage);
        backpack.applyPassivesTo(hero);
        return result;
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
            Layout layout, ItemManagementState state, String lootMessage) {
        while (true) {
            renderInventory(context, hero, layout, state, lootMessage);

            var event = context.pollOrWaitEvent(10);

            switch (event) {
                case null -> {
                }
                case PointerEvent pe -> {
                    if (handlePointerEvent(hero, layout, state, pe)) {
                        return Result.CONTINUE; // fermeture de l'inventaire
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
            Layout layout, ItemManagementState state, String lootMessage) {
        Equipment currentHeld = state.getHeldItem();
        int px = state.getPointerX();
        int py = state.getPointerY();
        var floatingItems = state.getFloatingItems();
        BackpackView bpView = layout.backpackView();
        int width = layout.screenWidth();
        int height = layout.screenHeight();
        int titleY = layout.titleY();

        context.renderFrame(g -> {
            // Fond assombri
            ViewUtils.drawBackground(g, BG_COLOR, width, height);

            // Titre
            g.setColor(Color.WHITE);
            String title = "INVENTORY (Press I to close, R to rotate an item, D to drop it)";
            int titleW = g.getFontMetrics().stringWidth(title);
            g.drawString(title, (width - titleW) / 2, titleY);

            // Message loot (affiché en jaune sous le titre)
            if (lootMessage != null) {
                g.setColor(Color.YELLOW);
                int msgW = g.getFontMetrics().stringWidth(lootMessage);
                g.drawString(lootMessage, (width - msgW) / 2, titleY + 25);
            }

            // Sac
            bpView.draw(g, hero.backpack());

            // Items flottants
            for (FloatingItem fi : floatingItems) {
                ViewUtils.drawFloatingItem(g, bpView, fi);
            }

            // Boutons
            drawButtons(g, width, height);

            // Item tenu à la souris
            if (currentHeld != null) {
                ViewUtils.drawHeldItem(g, bpView, currentHeld, px, py, hero.backpack());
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

        // Bouton Close
        if (ViewUtils.getLeaveButton(width, height).contains(x, y)) {
            ViewUtils.revalidateFloatingItems(hero.backpack(), state.getFloatingItems());
            if (state.getHeldItem() == null && state.getFloatingItems().isEmpty()) {
                return true; // fermer l'inventaire
            }
            return false;
        }

        // Bouton Trash
        if (ViewUtils.getTrashButton(width, height).contains(x, y)) {
            ViewUtils.trashHeldItem(state);
            return false;
        }

        // Interaction avec le sac
        BackpackView bpView = layout.backpackView();
        Backpack backpack = hero.backpack();
        if (state.getHeldItem() == null) {
            // Floating items en priorité (ils sont visuellement au-dessus)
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
                    x, y, state.getFloatingItems());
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
