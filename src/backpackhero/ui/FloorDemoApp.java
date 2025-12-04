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
        // entry point: starts the application with a black background
        Application.run(Color.BLACK, FloorDemoApp::floorGame);
    }

    private static Hero initHero() {
        // creates the hero and initializes their backpack
        var hero = new Hero();
        var backpack = new Backpack();
        hero.setBackpack(backpack);

        // starting items
        backpack.addEquipment(new Equipment(new Shield("Wooden Shield", 5, 1), 0), 0, 0);
        backpack.addEquipment(new Equipment(new Sword("Wooden Sword", 7, 1), 0), 0, 2);
        backpack.addEquipment(new Equipment(new ManaStone(3), 0), 2, 0);
        backpack.addEquipment(new Equipment(new Gold(10), 0), 2, 1);
        backpack.addEquipment(new Equipment(new Gold(20), 0), 2, 1);
        backpack.applyPassivesTo(hero); // updates stats based on items
        return hero;

    }

    private static void floorGame(ApplicationContext context) {
        // main game loop managing floors
        var screenInfo = context.getScreenInfo();
        var margin = 50;
        var availW = screenInfo.width() - 2 * margin;
        var availH = screenInfo.height() - 2 * margin;

        var hero = initHero();
        int floorLevel = 1;
        while (true) {
            // play the current floor
            if (!playFloor(context, hero, floorLevel, margin, availW, availH)) {
                IO.println("Thank you for playing!");
                context.dispose();
                return;
            }
            floorLevel++;
            // check if game is won
            if (checkVictory(floorLevel, context)) {
                return;
            }
        }
    }

    private static boolean checkVictory(int floorLevel, ApplicationContext context) {
        if (floorLevel > 3) {
            IO.println("Congratulations! You have finished the game!");
            context.dispose();
            return true;
        }
        return false;
    }

    private static boolean playFloor(ApplicationContext context, Hero hero, int level, int margin, int w, int h) {
        // initializes a new floor and handles the loop for that floor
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
        // handles events for the floor view
        var event = context.pollOrWaitEvent(10);
        if (event == null)
            return Result.CONTINUE;

        if (event instanceof KeyboardEvent ke) {
            return handleKeyboard(context, floor, view, hero, ke);
        }
        if (event instanceof PointerEvent pe) {
            return handlePointer(context, floor, view, hero, pe);
        }
        return Result.CONTINUE;
    }

    private static Result handleKeyboard(ApplicationContext context, Floor floor, FloorView view, Hero hero,
            KeyboardEvent ke) {
        if (ke.action() != KeyboardEvent.Action.KEY_PRESSED)
            return Result.CONTINUE;

        if (ke.key() == KeyboardEvent.Key.Q) {
            return Result.QUIT;
        }
        return Result.CONTINUE;
    }

    private static Result handlePointer(ApplicationContext context, Floor floor, FloorView view, Hero hero,
            PointerEvent pe) {
        if (pe.action() != PointerEvent.Action.POINTER_DOWN) {
            return Result.CONTINUE;
        }
        return handleClick(context, floor, view, pe, hero);
    }

    private static Result handleClick(ApplicationContext context, Floor floor, FloorView view, PointerEvent pe,
            Hero hero) {
        var location = pe.location();
        var screenInfo = context.getScreenInfo();
        var invBtn = FloorView.getInventoryButton(screenInfo.width(), screenInfo.height());

        // check inventory button click
        if (invBtn.contains(location.x(), location.y())) {
            InventoryView.openInventory(context, hero);
            FloorView.draw(context, floor, view);
            return Result.CONTINUE;
        }

        // check room click for movement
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
        return handleRoomType(context, floor, view, hero);
    }

    private static Result handleRoomType(ApplicationContext context, Floor floor, FloorView view, Hero hero) {
        // triggers events based on room type
        var type = floor.getCurrentRoom().getType();
        if (type == RoomType.ENEMY)
            return handleCombat(context, floor, view, hero);
        if (type == RoomType.HEALER)
            return handleHealer(context, floor, view, hero);
        if (type == RoomType.MERCHANT)
            return handleMerchant(context, floor, view, hero);
        if (type == RoomType.TREASURE)
            return handleTreasure(context, floor, view, hero);
        if (type == RoomType.EXIT)
            return Result.NEXT_FLOOR;
        return Result.CONTINUE;
    }

    private static Result handleTreasure(ApplicationContext context, Floor floor, FloorView view, Hero hero) {
        Result res = TreasureView.treasureLoop(context, hero, floor.getCurrentRoom());
        if (res == Result.QUIT) {
            return Result.QUIT;
        }
        FloorView.draw(context, floor, view);
        return Result.CONTINUE;
    }

    private static Result handleMerchant(ApplicationContext context, Floor floor, FloorView view, Hero hero) {
        Result res = MerchantView.merchantLoop(context, hero, floor.getCurrentRoom());
        if (res == Result.QUIT) {
            return Result.QUIT;
        }
        FloorView.draw(context, floor, view);
        return Result.CONTINUE;
    }

    private static Result handleHealer(ApplicationContext context, Floor floor, FloorView view, Hero hero) {
        Result res = HealerView.healerLoop(context, hero);
        if (res == Result.QUIT) {
            return Result.QUIT;
        }
        FloorView.draw(context, floor, view);
        return Result.CONTINUE;
    }

    private static Result handleCombat(ApplicationContext context, Floor floor, FloorView view, Hero hero) {
        // starts combat with a ratwolf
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

        return handlePostCombat(context, floor, view, hero);
    }

    private static Result handlePostCombat(ApplicationContext context, Floor floor, FloorView view, Hero hero) {
        // handles level up and clears the room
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
        // loop for spending expansion points
        var screenInfo = context.getScreenInfo();
        int bpHeight = (int) (Math.min(screenInfo.width(), screenInfo.height()) * 0.5);
        int bpWidth = BackpackView.initBackpackGraphics(0, 0, bpHeight, hero.backpack()).width();
        int bpX = (screenInfo.width() - bpWidth) / 2;
        int bpY = screenInfo.height() - bpHeight - 50;

        BackpackView bpView = BackpackView.initBackpackGraphics(bpX, bpY, bpHeight, hero.backpack());

        while (hero.getExpansionPoints() > 0) {
            renderLevelUp(context, hero, bpView);
            if (!processLevelUpEvents(context, hero, bpView)) {
                return false;
            }
        }
        return true;
    }

    private static boolean processLevelUpEvents(ApplicationContext context, Hero hero, BackpackView bpView) {
        var event = context.pollOrWaitEvent(10);
        if (event == null)
            return true;

        if (event instanceof KeyboardEvent ke && ke.key() == KeyboardEvent.Key.Q) {
            return false;
        }
        if (event instanceof PointerEvent pe && pe.action() == PointerEvent.Action.POINTER_DOWN) {
            handleLevelUpClick(pe, hero, bpView);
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
            // ignore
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
