package backpackhero.ui;

import java.awt.Color;
import com.github.forax.zen.Application;
import com.github.forax.zen.ApplicationContext;
import com.github.forax.zen.KeyboardEvent;
import com.github.forax.zen.PointerEvent;
import java.util.ArrayList;
import java.util.List;

import backpackhero.model.Floor;
import backpackhero.model.Hero;
import backpackhero.model.Backpack;
import backpackhero.model.Combat;
import backpackhero.model.Room;
import backpackhero.model.RoomType;
import backpackhero.model.Position;

import backpackhero.model.enemy.EnemyPool;
import backpackhero.model.enemy.Enemy;
import backpackhero.model.item.Equipment;
import backpackhero.model.item.Item;
import backpackhero.model.item.RagePotion;
import backpackhero.model.item.Sword;
import backpackhero.model.item.Gold;
import backpackhero.model.LootTable;
import backpackhero.model.Randoms;

import backpackhero.ui.room.FloorView;
import backpackhero.ui.inventory.InventoryView;
import backpackhero.ui.inventory.BackpackView;
import backpackhero.ui.room.TreasureView;
import backpackhero.ui.room.MerchantView;
import backpackhero.ui.room.HealerView;
import backpackhero.ui.room.CombatView;

import backpackhero.ui.menu.MainMenuView;
import backpackhero.ui.menu.GameOverView;
import backpackhero.ui.menu.VictoryView;
import backpackhero.ui.menu.HallOfFameView;

import backpackhero.model.HallOfFame;

/**
 * Main application class for the Backpack Hero game.
 * Initializes the game and handles the main loop.
 */
public class App {

    /** Background images for all room types and menus */
    private static final BackgroundLoader BACKGROUNDS = new BackgroundLoader(
            "src/resources/images/background",
            "corridor.jpg", // 0 - CORRIDOR
            "enemy.jpg", // 1 - ENEMY
            "treasure.jpg", // 2 - TREASURE
            "shop.jpg", // 3 - MERCHANT
            "healer.jpg", // 4 - HEALER
            "main_menu.jpg", // 5 - MAIN_MENU
            "defeat.jpg", // 6 - DEFEAT
            "victory.jpg"); // 7 - VICTORY

    private static final int MAX_FLOOR_LEVEL = 3;

    /** Holds the result and score from a completed game. */
    private record GameOutcome(Result result, int score) {
    }

    /**
     * Application entry point.
     *
     * @param args command-line arguments (unused)
     */
    public static void main(String[] args) {
        Randoms.setSeed(1);
        Application.run(Color.BLACK, App::floorGame);
    }

    private static Hero initHero() {
        var hero = new Hero();
        var backpack = new Backpack();
        hero.setBackpack(backpack);

        backpack.addEquipment(new Equipment(new Sword("Broken Sword", 3, 1), 0), 1, 2);

        backpack.applyPassivesTo(hero);
        return hero;

    }

    /**
     * Gets the background loader for accessing room background images.
     *
     * @return background loader instance
     */
    public static BackgroundLoader getBackgrounds() {
        return BACKGROUNDS;
    }

    private static void floorGame(ApplicationContext context) {
        var screenInfo = context.getScreenInfo();
        var margin = 50;
        var availW = screenInfo.width() - 2 * margin;
        var availH = screenInfo.height() - 2 * margin;

        // Main menu loop
        while (true) {
            var menuResult = MainMenuView.show(context);
            if (menuResult == Result.QUIT) {
                context.dispose();
                return;
            }
            if (menuResult == Result.HALL_OF_FAME) {
                HallOfFameView.show(context);
                continue; // Return to menu after viewing Hall of Fame
            }

            // Start a new game
            var gameResult = runGame(context, margin, availW, availH);

            // Save score to Hall of Fame
            if (gameResult.result() == Result.VICTORY || gameResult.result() == Result.HERO_DIED) {
                var hallOfFame = HallOfFame.load();
                hallOfFame.addScore(gameResult.score());
                hallOfFame.save();
            }

            // Handle game result
            switch (gameResult.result()) {
                case VICTORY -> {
                    var victoryResult = VictoryView.show(context, gameResult.score());
                    if (victoryResult == Result.QUIT) {
                        context.dispose();
                        return;
                    }
                    // Otherwise return to menu
                }
                case HERO_DIED -> {
                    var gameOverResult = GameOverView.show(context, gameResult.score());
                    if (gameOverResult == Result.QUIT) {
                        context.dispose();
                        return;
                    }
                    // Otherwise return to menu
                }
                case QUIT -> {
                    context.dispose();
                    return;
                }
                default -> {
                    /* continue to menu */ }
            }
        }
    }

    private static GameOutcome runGame(ApplicationContext context, int margin, int availW, int availH) {
        var hero = initHero();
        var floorLevel = 1;
        int keyFloor = 1 + Randoms.nextInt(3); // Key spawns on floor 1, 2, or 3

        while (true) {
            boolean spawnKey = (floorLevel == keyFloor);
            var floorResult = playFloor(context, hero, floorLevel, spawnKey, margin, availW, availH);

            switch (floorResult) {
                case QUIT -> {
                    return new GameOutcome(Result.QUIT, 0);
                }
                case HERO_DIED -> {
                    int score = hero.calculateScore(floorLevel);
                    return new GameOutcome(Result.HERO_DIED, score);
                }
                case NEXT_FLOOR -> {
                    floorLevel++;
                    if (floorLevel > MAX_FLOOR_LEVEL) {
                        int score = hero.calculateScore(floorLevel - 1);
                        return new GameOutcome(Result.VICTORY, score);
                    }
                }
                default -> {
                    /* continue */ }
            }
        }
    }

    private static Result playFloor(ApplicationContext context, Hero hero, int level, boolean spawnKey, int margin,
            int w, int h) {
        var floor = new Floor(level, spawnKey);
        var screenInfo = context.getScreenInfo();
        var view = FloorView.initFloorGraphics(margin, margin, w, h, floor, screenInfo.width(), screenInfo.height());
        FloorView.draw(context, floor, view);

        while (true) {
            var res = gameLoop(context, floor, view, hero);
            if (res == Result.QUIT) {
                return Result.QUIT;
            }
            if (res == Result.HERO_DIED) {
                return Result.HERO_DIED;
            }
            if (res == Result.NEXT_FLOOR) {
                return Result.NEXT_FLOOR;
            }
        }
    }

    private static Result gameLoop(ApplicationContext context, Floor floor, FloorView view, Hero hero) {
        var event = context.pollOrWaitEvent(10);

        switch (event) {
            case null -> {
                return Result.CONTINUE;
            }
            case KeyboardEvent ke -> {
                return handleKeyboard(context, floor, view, hero, ke);
            }
            case PointerEvent pe -> {
                return handlePointer(context, floor, view, hero, pe);
            }
            default -> {
                return Result.CONTINUE;
            }
        }
    }

    private static Result handleKeyboard(ApplicationContext context, Floor floor, FloorView view, Hero hero,
            KeyboardEvent ke) {
        if (ke.action() != KeyboardEvent.Action.KEY_PRESSED)
            return Result.CONTINUE;

        if (ke.key() == KeyboardEvent.Key.Q) {
            return Result.QUIT;
        }
        if (ke.key() == KeyboardEvent.Key.I) {
            var res = InventoryView.openInventory(context, hero);
            FloorView.draw(context, floor, view);
            if (res == Result.QUIT) {
                return Result.QUIT;
            }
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

        if (invBtn.contains(location.x(), location.y())) {
            var res = InventoryView.openInventory(context, hero);
            FloorView.draw(context, floor, view);
            if (res == Result.QUIT) {
                return Result.QUIT;
            }
            return Result.CONTINUE;
        }

        try {
            var row = view.rowFromY(location.y());
            var col = view.columnFromX(location.x());
            return handleMovement(context, floor, view, hero, row, col);
        } catch (IllegalArgumentException e) {
            return Result.CONTINUE;
        }
    }

    private static Result handleMovement(ApplicationContext context, Floor floor, FloorView view, Hero hero, int r,
            int c) {
        // Block movement to LOCKED_GATE without key
        var targetRoom = floor.roomAt(r, c);
        if (targetRoom != null && targetRoom.getType() == RoomType.LOCKED_GATE) {
            if (!hero.hasKey()) {
                return Result.CONTINUE;
            }
        }

        if (!floor.moveToRoom(r, c))
            return Result.CONTINUE;

        FloorView.draw(context, floor, view);
        return handleRoomType(context, floor, view, hero);
    }

    private static Result handleRoomType(ApplicationContext context, Floor floor, FloorView view, Hero hero) {
        return switch (floor.getCurrentRoom().getType()) {
            case ENEMY -> handleCombat(context, floor, view, hero);
            case HEALER -> handleHealer(context, floor, view, hero);
            case MERCHANT -> handleMerchant(context, floor, view, hero);
            case TREASURE -> handleTreasure(context, floor, view, hero);
            case LOCKED_GATE -> handleLockedGate(context, floor, view, hero);
            case EXIT -> Result.NEXT_FLOOR;
            default -> Result.CONTINUE;
        };
    }

    private static Result handleLockedGate(ApplicationContext context, Floor floor, FloorView view, Hero hero) {
        if (hero.hasKey()) {
            hero.consumeKey();
            floor.unlockGate();
            FloorView.draw(context, floor, view);
        }
        return Result.CONTINUE;
    }

    private static Result handleTreasure(ApplicationContext context, Floor floor, FloorView view, Hero hero) {
        var res = TreasureView.treasureLoop(context, hero, floor.getCurrentRoom());
        if (res == Result.QUIT) {
            return Result.QUIT;
        }
        FloorView.draw(context, floor, view);
        return Result.CONTINUE;
    }

    private static Result handleMerchant(ApplicationContext context, Floor floor, FloorView view, Hero hero) {
        var res = MerchantView.merchantLoop(context, hero, floor.getCurrentRoom());
        if (res == Result.QUIT) {
            return Result.QUIT;
        }
        FloorView.draw(context, floor, view);
        return Result.CONTINUE;
    }

    private static Result handleHealer(ApplicationContext context, Floor floor, FloorView view, Hero hero) {
        var res = HealerView.healerLoop(context, hero);
        if (res == Result.QUIT) {
            return Result.QUIT;
        }
        FloorView.draw(context, floor, view);
        return Result.CONTINUE;
    }

    private static Result handleCombat(ApplicationContext context, Floor floor, FloorView view, Hero hero) {
        // Spawn enemies based on floor level
        var enemies = spawnEnemiesForFloor(floor.getFloorNumber());
        var combat = new Combat(hero, enemies);

        if (!CombatView.combatLoop(context, combat)) {
            return Result.QUIT;
        }

        if (!hero.isAlive()) {
            return Result.HERO_DIED;
        }

        hero.clearStatusEffects();
        return handlePostCombat(context, floor, view, hero);
    }

    /**
     * Spawns enemies for a floor using EnemyPool.
     * Delegates to the data-driven pool system.
     */
    private static List<Enemy> spawnEnemiesForFloor(int floorLevel) {
        int count = EnemyPool.getEnemyCount(floorLevel);
        return EnemyPool.spawnMultipleForFloor(floorLevel, count);
    }

    private static Result handlePostCombat(ApplicationContext context, Floor floor, FloorView view, Hero hero) {
        if (hero.getExpansionPoints() > 0) {
            if (!handleLevelUp(context, hero)) {
                return Result.QUIT;
            }
        }

        var lootItems = LootTable.offerCombat(1);
        if (!lootItems.isEmpty()) {
            // Create temporary room with loot as Equipment
            var lootRoom = new Room(RoomType.TREASURE, new Position(0, 0));
            var lootEquipments = new ArrayList<Equipment>();
            for (Item item : lootItems) {
                lootEquipments.add(new Equipment(item, 0));
            }
            lootRoom.setRoomInventory(lootEquipments);

            var lootResult = TreasureView.treasureLoop(context, hero, lootRoom);
            if (lootResult == Result.QUIT) {
                return Result.QUIT;
            }
        }

        floor.clearCurrentRoom();
        FloorView.draw(context, floor, view);
        return Result.CONTINUE;
    }

    private static boolean handleLevelUp(ApplicationContext context, Hero hero) {
        var screenInfo = context.getScreenInfo();
        var bpView = ViewUtils.createCenteredBackpackView(
                screenInfo.width(), screenInfo.height(), hero.backpack(), 0.5, 50);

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

        switch (event) {
            case null -> {
                return true;
            }
            case KeyboardEvent ke -> {
                if (ke.key() == KeyboardEvent.Key.Q) {
                    return false;
                }
                return true;
            }
            case PointerEvent pe -> {
                if (pe.action() == PointerEvent.Action.POINTER_DOWN) {
                    handleLevelUpClick(pe, hero, bpView);
                }
                return true;
            }
            default -> {
                return true;
            }
        }
    }

    private static void renderLevelUp(ApplicationContext context, Hero hero, BackpackView bpView) {
        context.renderFrame(g -> {
            var screen = context.getScreenInfo();
            // Use enemy background for level-up screen
            var background = App.getBackgrounds().image(RoomType.ENEMY.ordinal());
            ViewUtils.drawBackground(g, background, screen.width(), screen.height());

            g.setColor(Color.WHITE);
            var msg = "LEVEL UP! Choose " + hero.getExpansionPoints() + " cells to unlock.";
            var textX = (screen.width() / 2) - (msg.length() * 3);
            g.drawString(msg, textX, 100);

            bpView.draw(g, hero.backpack());
        });
    }

    private static void handleLevelUpClick(PointerEvent pe, Hero hero, BackpackView bpView) {
        try {
            var row = bpView.rowFromY(pe.location().y());
            var col = bpView.columnFromX(pe.location().x());
            tryActivateCell(hero, row, col);
        } catch (IllegalArgumentException e) {
            // ignore
        }
    }

    private static void tryActivateCell(Hero hero, int row, int col) {
        var bp = hero.backpack();
        if (bp.isActiveCell(row, col))
            return;

        if (bp.isAdjacentToActive(row, col)) {
            if (hero.spendExpansionPoint()) {
                bp.activateCell(row, col);
            }
        }
    }
}
