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
import backpackhero.model.enemy.Enemy;
import backpackhero.model.enemy.SmallRatwolf;
import backpackhero.model.enemy.Ratwolf;
import backpackhero.model.item.Equipment;
import backpackhero.model.item.Sword;
import backpackhero.model.item.Shield;
import backpackhero.model.item.ManaStone;

public class FloorDemoApp {

    public static void main(String[] args) {
        // Init Hero
        Hero hero = new Hero();
        Backpack backpack = new Backpack();
        hero.setBackpack(backpack);

        // Add starter items
        backpack.addEquipment(new Equipment(new Shield(5), 0), 0, 0);
        backpack.addEquipment(new Equipment(new Sword(7), 0), 0, 2);
        backpack.addEquipment(new Equipment(new ManaStone(3), 0), 2, 0);
        backpack.applyPassivesTo(hero);

        Application.run(Color.BLACK, context -> floorGame(context, hero));
    }

    private static void floorGame(ApplicationContext context, Hero hero) {
        var screenInfo = context.getScreenInfo();
        int margin = 50;
        int availW = screenInfo.width() - 2 * margin;
        int availH = screenInfo.height() - 2 * margin;

        int floorLevel = 1;
        while (true) {
            if (!playFloor(context, hero, floorLevel, margin, availW, availH)) {
                break;
            }
            floorLevel++;
            if (floorLevel > 3) {
                System.out.println("Congratulations! You have finished the game!");
                context.dispose();
                return;
            }
        }
    }

    private static boolean playFloor(ApplicationContext context, Hero hero, int level, int margin, int w, int h) {
        Floor floor = new Floor(level);
        FloorView view = FloorView.initFloorGraphics(margin, margin, w, h, floor);
        FloorView.draw(context, floor, view);

        while (true) {
            Result res = gameLoop(context, floor, view, hero);
            if (res == Result.QUIT) {
                context.dispose();
                return false;
            }
            if (res == Result.NEXT_FLOOR)
                return true;
        }
    }

    private enum Result {
        CONTINUE, QUIT, NEXT_FLOOR
    }

    private static Result gameLoop(ApplicationContext context, Floor floor, FloorView view, Hero hero) {
        var event = context.pollOrWaitEvent(10);
        if (event == null)
            return Result.CONTINUE;

        if (event instanceof KeyboardEvent ke) {
            if (ke.action() == KeyboardEvent.Action.KEY_PRESSED) {
                if (ke.key() == KeyboardEvent.Key.Q) {
                    return Result.QUIT;
                }
                if (ke.key() == KeyboardEvent.Key.I) {
                    FloorView.draw(context, floor, view);
                    return Result.CONTINUE;
                }
            }
        }
        if (event instanceof PointerEvent pe && pe.action() == PointerEvent.Action.POINTER_DOWN) {
            return handleClick(context, floor, view, pe, hero);
        }
        return Result.CONTINUE;
    }

    private static Result handleClick(ApplicationContext context, Floor floor, FloorView view, PointerEvent pe,
            Hero hero) {
        var location = pe.location();
        try {
            int row = (int) ((location.y() - view.yOrigin()) / view.squareSize());
            int col = (int) ((location.x() - view.xOrigin()) / view.squareSize());
            return handleMovement(context, floor, view, hero, row, col);
        } catch (Exception e) {
            return Result.CONTINUE;
        }
    }

    private static Result handleMovement(ApplicationContext context, Floor floor, FloorView view, Hero hero, int r,
            int c) {
        if (!floor.moveToRoom(r, c))
            return Result.CONTINUE;

        FloorView.draw(context, floor, view);
        if (floor.getCurrentRoom().getType() == RoomType.ENEMY) {
            return handleCombat(context, floor, view, hero);
        }
        if (floor.getCurrentRoom().getType() == RoomType.EXIT) {
            return Result.NEXT_FLOOR;
        }
        return Result.CONTINUE;
    }

    private static Result handleCombat(ApplicationContext context, Floor floor, FloorView view, Hero hero) {
        Enemy enemy = Ratwolf.spawn();
        Combat combat = new Combat(hero, enemy);

        if (!CombatView.combatLoop(context, combat)) {
            return Result.QUIT;
        }

        if (!hero.isAlive()) {
            System.out.println("GAME OVER");
            context.dispose();
            return Result.QUIT;
        }
        System.out.println("Victory!");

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
        int bpSize = 300;
        int bpX = 50;
        int bpY = 300;
        BackpackView bpView = BackpackView.initBackpackGraphics(bpX, bpY, bpSize, hero.backpack());

        while (hero.getExpansionPoints() > 0) {
            renderLevelUp(context, hero, bpView);

            var event = context.pollOrWaitEvent(10);
            if (event == null)
                continue;

            if (!processLevelUpEvent(event, hero, bpView)) {
                return false;
            }
        }
        return true;
    }

    private static void renderLevelUp(ApplicationContext context, Hero hero, BackpackView bpView) {
        context.renderFrame(g -> {
            g.setColor(Color.GRAY);
            g.fill(new java.awt.geom.Rectangle2D.Float(0, 0, 1000, 1000));
            g.setColor(Color.WHITE);
            g.drawString("LEVEL UP! Choose " + hero.getExpansionPoints() + " cells to unlock.", 50, 50);
            bpView.draw(g, hero.backpack());
        });
    }

    private static boolean processLevelUpEvent(com.github.forax.zen.Event event, Hero hero, BackpackView bpView) {
        if (event instanceof KeyboardEvent ke && ke.key() == KeyboardEvent.Key.Q) {
            return false;
        }
        if (event instanceof PointerEvent pe && pe.action() == PointerEvent.Action.POINTER_DOWN) {
            handleLevelUpClick(pe, hero, bpView);
        }
        return true;
    }

    private static void handleLevelUpClick(PointerEvent pe, Hero hero, BackpackView bpView) {
        try {
            int row = bpView.rowFromY(pe.location().y());
            int col = bpView.columnFromX(pe.location().x());
            tryActivateCell(hero, row, col);
        } catch (IllegalArgumentException e) {
            // Ignore clicks outside
        }
    }

    private static void tryActivateCell(Hero hero, int row, int col) {
        Backpack bp = hero.backpack();
        if (bp.isActiveCell(row, col))
            return;

        if (isAdjacentToActive(bp, row, col)) {
            if (hero.spendExpansionPoint()) {
                bp.activateCell(row, col);
            }
        }
    }

    private static boolean isAdjacentToActive(Backpack bp, int row, int col) {
        int[] dr = { -1, 1, 0, 0 };
        int[] dc = { 0, 0, -1, 1 };
        for (int i = 0; i < 4; i++) {
            int nr = row + dr[i];
            int nc = col + dc[i];
            if (nr >= 0 && nr < bp.maxRows() && nc >= 0 && nc < bp.maxCols() && bp.isActiveCell(nr, nc)) {
                return true;
            }
        }
        return false;
    }
}
