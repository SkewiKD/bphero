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
    private static final Color BG_COLOR = new Color(0, 0, 0, 200);

    // Layout fixe de l’écran d’inventaire
    private record Layout(int screenWidth, int screenHeight, int titleY, BackpackView backpackView) {
    }

    // État mutable de l’écran d’inventaire
    private static final class InventoryState {
        Equipment heldItem;
        int pointerX;
        int pointerY;
        final List<FloatingItem> floatingItems = new ArrayList<>();
    }

    /** Ouvre l’inventaire et gère la boucle jusqu’à fermeture. */
    public static void openInventory(ApplicationContext context, Hero hero) {
        var layout = createLayout(context, hero);
        var state = new InventoryState();
        inventoryLoop(context, hero, layout, state);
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

    private static void inventoryLoop(ApplicationContext context, Hero hero,
            Layout layout, InventoryState state) {
        while (true) {
            renderInventory(context, hero, layout, state);

            var event = context.pollOrWaitEvent(10);

            switch (event) {
                case null -> {
                    // rien
                }
                case PointerEvent pe -> {
                    handlePointerEvent(hero, layout.backpackView(), state, pe);
                }
                case KeyboardEvent ke -> {
                    if (ke.action() == KeyboardEvent.Action.KEY_PRESSED) {
                        if (!handleKeyEvent(hero, state, ke, context)) {
                            return; // fermeture de l’inventaire
                        }
                    }
                }
                default -> {
                }
            }
        }
    }

    // ---------------------------------------------------------------------------
    // Rendu
    // ---------------------------------------------------------------------------

    private static void renderInventory(ApplicationContext context, Hero hero,
            Layout layout, InventoryState state) {
        Equipment currentHeld = state.heldItem;
        int px = state.pointerX;
        int py = state.pointerY;
        var floating = List.copyOf(state.floatingItems);
        BackpackView bpView = layout.backpackView();
        int width = layout.screenWidth();
        int height = layout.screenHeight();
        int titleY = layout.titleY();

        context.renderFrame(g -> {
            // Fond assombri
            g.setColor(BG_COLOR);
            g.fill(new Rectangle2D.Float(0, 0, width, height));

            // Titre
            g.setColor(Color.WHITE);
            String title = "INVENTORY (Press I to close)";
            int titleW = g.getFontMetrics().stringWidth(title);
            g.drawString(title, (width - titleW) / 2, titleY);

            // Sac
            bpView.draw(g, hero.backpack());

            // Items flottants
            for (FloatingItem fi : floating) {
                ViewUtils.drawFloatingItem(g, bpView, fi);
            }

            // Item tenu à la souris
            if (currentHeld != null) {
                drawHeldItem(g, bpView, currentHeld, px, py, hero.backpack());
            }
        });
    }

    // ---------------------------------------------------------------------------
    // Gestion des événements
    // ---------------------------------------------------------------------------

    private static void handlePointerEvent(Hero hero, BackpackView bpView,
            InventoryState state, PointerEvent pe) {
        state.pointerX = pe.location().x();
        state.pointerY = pe.location().y();

        if (pe.action() != PointerEvent.Action.POINTER_DOWN) {
            return;
        }

        Backpack backpack = hero.backpack();
        if (state.heldItem == null) {
            // Essayer de ramasser : d’abord dans la grille, puis parmi les flottants
            state.heldItem = tryPickUp(bpView, backpack, state.pointerX, state.pointerY);
            if (state.heldItem == null) {
                state.heldItem = tryPickUpFloating(state.floatingItems, bpView,
                        state.pointerX, state.pointerY);
            }
        } else {
            // Essayer de déposer
            boolean dropped = ViewUtils.tryDrop(bpView, backpack, state.heldItem,
                    state.pointerX, state.pointerY, state.floatingItems);
            if (dropped) {
                state.heldItem = null;
            }
        }

        // Après toute action, on tente de reposer les items flottants
        ViewUtils.revalidateFloatingItems(backpack, state.floatingItems);
    }

    /**
     * @return false si on doit fermer l’inventaire, true sinon.
     */
    private static boolean handleKeyEvent(Hero hero, InventoryState state,
            KeyboardEvent ke, ApplicationContext context) {
        // Quitter le jeu
        if (ke.key() == KeyboardEvent.Key.Q) {
            context.dispose();
            System.exit(0);
        }

        // Fermer l’inventaire
        if (ke.key() == KeyboardEvent.Key.I) {
            ViewUtils.revalidateFloatingItems(hero.backpack(), state.floatingItems);
            if (state.heldItem == null && state.floatingItems.isEmpty()) {
                return false; // ok pour fermer
            }
        }

        // Rotation de l’item tenu (si autorisé)
        if (ke.key() == KeyboardEvent.Key.R && state.heldItem != null) {
            if (state.heldItem.item().canRotate()) {
                state.heldItem = state.heldItem.rotate();
            }
        }

        return true;
    }

    // ---------------------------------------------------------------------------
    // Logique d’inventaire
    // ---------------------------------------------------------------------------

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
            // Click hors grille : on ignore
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
                if (fi.containsClick(row, col)) {
                    floatingItems.remove(i);
                    return fi.equipment();
                }
            }
        } catch (IllegalArgumentException e) {
            // Hors sac
        }
        return null;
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
            // hors sac => prévisualisation libre (pas de snapping)
        }

        int drawX = x;
        int drawY = y;
        // Si on est sur une case de la grille, on snap sur la grille (pas entre 2
        // cases)
        if (row != -1 && col != -1) {
            drawX = bpView.xFromColumn(col);
            drawY = bpView.yFromRow(row);
        }

        ViewUtils.drawItemShape(g, bpView, item, drawX, drawY, valid);

        if (valid) {
            g.setColor(Color.WHITE);
            g.drawString(item.item().getName(), drawX, drawY - 5);
        }
    }
}
