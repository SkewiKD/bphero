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

    // Item flottant, “accroché” à une position de grille
    private record FloatingItem(Equipment equipment, int row, int col) {
    }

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

    private InventoryView() {
        // utilitaire statique
    }

    /** Ouvre l’inventaire et gère la boucle jusqu’à fermeture. */
    public static void openInventory(ApplicationContext context, Hero hero) {
        var layout = createLayout(context, hero);
        var state = new InventoryState();
        inventoryLoop(context, hero, layout, state);
    }

    // ---------------------------------------------------------------------------
    // Layout & boucle principale
    // ---------------------------------------------------------------------------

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

    private static void inventoryLoop(ApplicationContext context, Hero hero,
            Layout layout, InventoryState state) {
        while (true) {
            renderInventory(context, hero, layout, state);

            var event = context.pollOrWaitEvent(10);

            switch (event) {
                case null -> {
                    continue;
                }
                case PointerEvent pe -> {
                    handlePointerEvent(hero, layout.backpackView(), state, pe);
                }
                case KeyboardEvent ke -> {
                    if (ke.action() == KeyboardEvent.Action.KEY_PRESSED) {
                        if (!handleKeyEvent(hero, state, ke, context)) {
                            return;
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
        var floatingCopy = List.copyOf(state.floatingItems); // éviter modif concurrente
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
            for (FloatingItem fi : floatingCopy) {
                drawFloatingItem(g, bpView, fi);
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
            boolean dropped = tryDrop(bpView, backpack, state.heldItem,
                    state.pointerX, state.pointerY, state.floatingItems);
            if (dropped) {
                state.heldItem = null;
            }
        }

        // Après toute action, on tente de reposer les items flottants
        revalidateFloatingItems(backpack, state.floatingItems);
    }

    /**
     * @return false si on doit fermer l’inventaire, true sinon.
     */
    private static boolean handleKeyEvent(Hero hero, InventoryState state,
            KeyboardEvent ke, ApplicationContext context) {
        if (ke.key() == KeyboardEvent.Key.Q) {
            context.dispose();
            System.exit(0); // tu peux aussi remonter l’info au contrôleur si tu veux éviter ça
        }

        if (ke.key() == KeyboardEvent.Key.I) {
            revalidateFloatingItems(hero.backpack(), state.floatingItems);
            if (state.heldItem == null && state.floatingItems.isEmpty()) {
                return false; // ok pour fermer
            }
        }

        if (ke.key() == KeyboardEvent.Key.R && state.heldItem != null) {
            if (state.heldItem.item().canRotate()) {
                state.heldItem = state.heldItem.rotate();
            }
        }

        return true;
    }

    // ---------------------------------------------------------------------------
    // Logique d’inventaire (identique à ta version, juste factorisée)
    // ---------------------------------------------------------------------------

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
                var shape = fi.equipment().getCurrentShape();
                for (var pos : shape.getOccupiedPositions()) {
                    if (fi.row() + pos.row() == row && fi.col() + pos.col() == col) {
                        floatingItems.remove(i);
                        return fi.equipment();
                    }
                }
            }
        } catch (IllegalArgumentException e) {
            // Hors sac
        }
        return null;
    }

    private static boolean tryDrop(BackpackView bpView, Backpack backpack,
            Equipment item, int x, int y,
            List<FloatingItem> floatingItems) {
        try {
            int row = bpView.rowFromY(y);
            int col = bpView.columnFromX(x);

            // 1. Tentative de placement valide
            if (backpack.canPlaceEquipment(item, row, col)) {
                backpack.addEquipment(item, row, col);
                return true;
            }

            // 2. Placement flottant dans les bornes de la grille
            if (row >= 0 && row < backpack.maxRows()
                    && col >= 0 && col < backpack.maxCols()) {
                floatingItems.add(new FloatingItem(item, row, col));
                return true;
            }
        } catch (IllegalArgumentException e) {
            // Drop totalement hors sac : on garde l’item en main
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
            // hors sac => prévisualisation libre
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
}
