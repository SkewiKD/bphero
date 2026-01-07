package backpackhero.ui;

import java.util.ArrayList;
import java.util.Objects;

import com.github.forax.zen.ApplicationContext;
import com.github.forax.zen.KeyboardEvent;
import com.github.forax.zen.PointerEvent;

import backpackhero.model.Backpack;
import backpackhero.model.Floor;
import backpackhero.model.Hero;
import backpackhero.model.LootTable;
import backpackhero.model.Position;
import backpackhero.model.Randoms;
import backpackhero.model.Room;
import backpackhero.model.RoomType;
import backpackhero.model.item.Equipment;
import backpackhero.model.item.Item;
import backpackhero.model.item.Sword;
import backpackhero.ui.inventory.InventoryView;
import backpackhero.ui.room.FloorView;
import backpackhero.ui.room.RoomHandler;
import backpackhero.ui.room.TreasureView;
import backpackhero.model.enemy.Enemy;
import backpackhero.model.enemy.EnemyPool;

import java.util.List;

public class GameController {

    private static final int MAX_FLOOR_LEVEL = 3;

    private static Hero initHero() {
        var hero = new Hero();
        var backpack = new Backpack();
        hero.setBackpack(backpack);

        backpack.addEquipment(new Equipment(new Sword("Broken Sword", 3, 1), 0), 1, 2);

        backpack.applyPassivesTo(hero);
        return hero;

    }

    /** Holds the result and score from a completed game. */
    public record GameOutcome(Result result, int score) {
        public GameOutcome {
            Objects.requireNonNull(result, "result");
        }
    }

    public static GameOutcome runGame(ApplicationContext context, int margin, int availW, int availH) {
        Objects.requireNonNull(context, "context");
        var hero = initHero();
        var floorLevel = 1;
        var keyFloor = 1 + Randoms.nextInt(3); // Key spawns on floor 1, 2, or 3

        while (true) {
            var spawnKey = (floorLevel == keyFloor);
            var floorResult = playFloor(context, hero, floorLevel, spawnKey, margin, availW, availH);

            switch (floorResult) {
                case QUIT -> {
                    return new GameOutcome(Result.QUIT, 0);
                }
                case HERO_DIED -> {
                    var score = hero.calculateScore(floorLevel);
                    return new GameOutcome(Result.HERO_DIED, score);
                }
                case NEXT_FLOOR -> {
                    floorLevel++;
                    if (floorLevel > MAX_FLOOR_LEVEL) {
                        var score = hero.calculateScore(floorLevel - 1);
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

    public static Result handlePostCombat(ApplicationContext context, Floor floor, FloorView view, Hero hero) {
        Objects.requireNonNull(context, "context");
        Objects.requireNonNull(floor, "floor");
        Objects.requireNonNull(view, "view");
        Objects.requireNonNull(hero, "hero");
        if (hero.getExpansionPoints() > 0) {
            var res = LevelUpScreen.run(context, hero);
            if (res == Result.QUIT)
                return Result.QUIT;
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

    public static List<Enemy> spawnEnemiesForFloor(int floorLevel) {
        int count = EnemyPool.getEnemyCount(floorLevel);
        return EnemyPool.spawnMultipleForFloor(floorLevel, count);
    }

    private static Result handleRoomType(ApplicationContext context, Floor floor, FloorView view, Hero hero) {
        return switch (floor.getCurrentRoom().getType()) {
            case ENEMY -> RoomHandler.handleCombat(context, floor, view, hero);
            case HEALER -> RoomHandler.handleHealer(context, floor, view, hero);
            case MERCHANT -> RoomHandler.handleMerchant(context, floor, view, hero);
            case TREASURE -> RoomHandler.handleTreasure(context, floor, view, hero);
            case LOCKED_GATE -> RoomHandler.handleLockedGate(context, floor, view, hero);
            case EXIT -> Result.NEXT_FLOOR;
            default -> Result.CONTINUE;
        };
    }
}
