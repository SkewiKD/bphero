package backpackhero.ui;

import java.awt.Color;
import com.github.forax.zen.Application;
import com.github.forax.zen.ApplicationContext;
import com.github.forax.zen.KeyboardEvent;
import com.github.forax.zen.PointerEvent;

import backpackhero.model.Floor;
import backpackhero.model.RoomType;
import backpackhero.model.Hero;
import backpackhero.model.Backpack;
import backpackhero.model.Combat;

import backpackhero.model.enemy.Ratwolf;
import backpackhero.model.item.Equipment;
import backpackhero.model.item.Sword;
import backpackhero.model.item.Gold;
import backpackhero.model.item.Shield;
import backpackhero.model.item.ManaStone;
import java.awt.geom.Rectangle2D;

public class FloorDemoApp {

    public static void main(String[] args) {

        Application.run(Color.BLACK, FloorDemoApp::floorGame);
    }

    private static Hero initHero() {
        var hero = new Hero();
        var backpack = new Backpack();
        hero.setBackpack(backpack);

        // items de départ
        backpack.addEquipment(new Equipment(new Shield("Wooden Shield", 5, 1), 0), 0, 0);
        backpack.addEquipment(new Equipment(new Sword("Wooden Sword", 7, 1), 0), 0, 2);
        backpack.addEquipment(new Equipment(new ManaStone(3), 0), 2, 0);
        backpack.addEquipment(new Equipment(new Gold(10), 0), 2, 1);
        backpack.addEquipment(new Equipment(new Gold(20), 0), 2, 1);
        backpack.applyPassivesTo(hero);
        return hero;

    }

    private static void floorGame(ApplicationContext context) {
        var screenInfo = context.getScreenInfo();
        var margin = 50;
        var availW = screenInfo.width() - 2 * margin;
        var availH = screenInfo.height() - 2 * margin;

        var hero = initHero();

        int floorLevel = 1;
        while (true) {
            if (!playFloor(context, hero, floorLevel, margin, availW, availH)) {
                // soit Q, soit mort
                IO.println("Thank you for playing!");
                context.dispose();
                return;
            }
            floorLevel++;
            if (floorLevel > 3) {
                IO.println("Congratulations! You have finished the game!");
                context.dispose();
                return;
            }
        }
    }

    private static boolean playFloor(ApplicationContext context, Hero hero, int level, int margin, int w, int h) {
        var floor = new Floor(level);
        var view = FloorView.initFloorGraphics(margin, margin, w, h, floor);
        FloorView.draw(context, floor, view);

        while (true) {
            var res = gameLoop(context, floor, view, hero);
            if (res == Result.QUIT) {
                return false;
            }
            if (res == Result.NEXT_FLOOR)
                return true;
        }
    }

    private static Result gameLoop(ApplicationContext context, Floor floor, FloorView view, Hero hero) {
        var event = context.pollOrWaitEvent(10);
        switch (event) {
            case null:
                return Result.CONTINUE;

            case KeyboardEvent ke:
                if (ke.action() == KeyboardEvent.Action.KEY_PRESSED) {
                    if (ke.key() == KeyboardEvent.Key.Q) {
                        return Result.QUIT;
                    }
                    if (ke.key() == KeyboardEvent.Key.I) {
                        InventoryView.openInventory(context, hero);
                        FloorView.draw(context, floor, view);
                        return Result.CONTINUE;
                    }
                }
                return Result.CONTINUE;

            case PointerEvent pe:
                if (pe.action() != PointerEvent.Action.POINTER_DOWN) {
                    return Result.CONTINUE;
                }
                return handleClick(context, floor, view, pe, hero);
        }
    }

    private static Result handleClick(ApplicationContext context, Floor floor, FloorView view, PointerEvent pe,
            Hero hero) {
        var location = pe.location();
        try {
            int row = view.rowFromY(location.y());
            int col = view.columnFromX(location.x());
            return handleMovement(context, floor, view, hero, row, col);
        } catch (IllegalArgumentException e) {
            return Result.CONTINUE;
        }
    }

    private static Result handleMovement(ApplicationContext context, Floor floor, FloorView view, Hero hero, int r,
            int c) {
        if (!floor.moveToRoom(r, c))
            return Result.CONTINUE;

        FloorView.draw(context, floor, view);
        var type = floor.getCurrentRoom().getType();

        if (type == RoomType.ENEMY) {
            return handleCombat(context, floor, view, hero);
        }
        if (type == RoomType.EXIT) {
            return Result.NEXT_FLOOR;
        }
        return Result.CONTINUE;
    }

    private static Result handleCombat(ApplicationContext context, Floor floor, FloorView view, Hero hero) {
        var enemy = Ratwolf.spawn();
        var combat = new Combat(hero, enemy);

        if (!CombatView.combatLoop(context, combat)) {
            return Result.QUIT;
        }

        if (!hero.isAlive()) {
            IO.println("GAME OVER");
            context.dispose();
            return Result.QUIT;
        }
        // Level Up Check
        if (hero.getExpansionPoints() > 0) {
            if (!handleLevelUp(context, hero)) {
                return Result.QUIT;
            }
        }

        floor.clearCurrentRoom();
        FloorView.draw(context, floor, view);
        return Result.CONTINUE;
    }

    private static boolean handleLevelUp(ApplicationContext context, Hero hero) {
        var screenInfo = context.getScreenInfo();
        int width = screenInfo.width();
        int height = screenInfo.height();

        // Calculate backpack size and position (same logic as CombatView)
        int bpHeight = (int) (Math.min(width, height) * 0.5);

        // Create a temporary view to get the width
        var tempView = BackpackView.initBackpackGraphics(0, 0, bpHeight, hero.backpack());
        int bpWidth = tempView.width();

        // Center horizontally, place at bottom with some padding
        int bpX = (width - bpWidth) / 2;
        int bpY = height - bpHeight - 50;

        BackpackView bpView = BackpackView.initBackpackGraphics(bpX, bpY, bpHeight, hero.backpack());

        while (hero.getExpansionPoints() > 0) {
            renderLevelUp(context, hero, bpView);

            var event = context.pollOrWaitEvent(10);
            if (event == null) {
                continue;
            }

            switch (event) {
                case KeyboardEvent ke -> {
                    if (ke.key() == KeyboardEvent.Key.Q) {
                        return false;
                    }
                }
                case PointerEvent pe -> {
                    if (pe.action() == PointerEvent.Action.POINTER_DOWN) {
                        handleLevelUpClick(pe, hero, bpView);
                    }
                }
                default -> {
                }
            }
        }
        return true;
    }

    private static void renderLevelUp(ApplicationContext context, Hero hero, BackpackView bpView) {
        context.renderFrame(g -> {
            var screen = context.getScreenInfo();

            g.setColor(Color.GRAY);
            g.fill(new Rectangle2D.Float(0, 0, screen.width(), screen.height()));

            g.setColor(Color.WHITE);
            String msg = "LEVEL UP! Choose " + hero.getExpansionPoints() + " cells to unlock.";
            // Simple centering estimation (since we don't have FontMetrics easily
            // accessible in this context without more setup)
            // We'll just center it roughly based on screen width
            int textX = (screen.width() / 2) - (msg.length() * 3);
            g.drawString(msg, textX, 100);

            bpView.draw(g, hero.backpack());
        });
    }

    private static void handleLevelUpClick(PointerEvent pe, Hero hero, BackpackView bpView) {
        try {
            int row = bpView.rowFromY(pe.location().y());
            int col = bpView.columnFromX(pe.location().x());
            tryActivateCell(hero, row, col);
        } catch (IllegalArgumentException e) {

        }
    }

    private static void tryActivateCell(Hero hero, int row, int col) {
        Backpack bp = hero.backpack();
        if (bp.isActiveCell(row, col))
            return;

        if (bp.isAdjacentToActive(row, col)) {
            if (hero.spendExpansionPoint()) {
                bp.activateCell(row, col);
            }
        }
    }
}
