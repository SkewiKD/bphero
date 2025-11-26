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
import backpackhero.model.enemy.EnemyAction;
import backpackhero.model.item.Equipment;
import backpackhero.model.item.Sword;
import backpackhero.model.item.Shield;
import java.util.Map;

public class FloorDemoApp {

    public static void main(String[] args) {
        // Init Hero
        Hero hero = new Hero();
        Backpack backpack = new Backpack();
        hero.setBackpack(backpack);

        // Add starter items
        backpack.addEquipment(new Equipment(new Shield(5), 0), 0, 0);
        backpack.addEquipment(new Equipment(new Sword(7), 0), 0, 2);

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
        System.out.println("--- Floor " + level + " generated ---");

        while (true) {
            Result res = gameLoop(context, floor, view, hero);
            if (res == Result.QUIT) {
                System.out.println("Thank you for playing!");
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
            if (ke.action() == KeyboardEvent.Action.KEY_PRESSED && ke.key() == KeyboardEvent.Key.Q) {
                return Result.QUIT;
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
        System.out.println("Encountered Enemy!");
        Enemy enemy = new Enemy("Rat", 20, 5, 5, 10, Map.of(EnemyAction.ATTACK, 2, EnemyAction.DEFEND, 1));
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
        floor.clearCurrentRoom();
        FloorView.draw(context, floor, view);
        return Result.CONTINUE;
    }
}
