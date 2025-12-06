# Backpack Hero - Complete Javadoc Reference
# Generated: 2025-12-06 (Updated)
# Java 25 | Zen5 Graphics Library
# Covers: All packages, classes, methods, and fields

================================================================================
MODULE: BackPackHero
================================================================================

```java
/**
 * Main module for the Backpack Hero roguelike game.
 * <p>
 * This module provides a turn-based dungeon crawler where the player manages
 * inventory within a grid-based backpack, navigates procedurally generated floors,
 * and engages in tactical combat using equipped items.
 * 
 * @requires java.desktop for AWT/Graphics2D rendering
 * @requires zen for the Zen5 application framework
 */
module BackPackHero {
    requires java.desktop;
    requires zen;
}
```

================================================================================
PACKAGE: backpackhero.model
================================================================================

--------------------------------------------------------------------------------
Record: backpackhero.model.Position
--------------------------------------------------------------------------------

```java
/**
 * Immutable 2D grid coordinate representing a position in the dungeon or backpack.
 * <p>
 * Used throughout the model to express locations without mutability concerns.
 * Record semantics provide automatic {@code equals()}, {@code hashCode()}, and {@code toString()}.
 *
 * @param row the row index (0-indexed, increases downward)
 * @param col the column index (0-indexed, increases rightward)
 */
public record Position(int row, int col) { }
```

-- Methods --

```java
/**
 * Returns a new position offset by the given direction.
 *
 * @param dir the direction to move toward
 * @return a new Position shifted by the direction's row and column offsets
 */
public Position moved(Direction dir)
```

--------------------------------------------------------------------------------
Enum: backpackhero.model.Direction
--------------------------------------------------------------------------------

```java
/**
 * Enumerates the four cardinal directions for grid-based navigation.
 * <p>
 * Each constant carries row and column offset values used for movement
 * and adjacency calculations in both the dungeon floor and backpack grid.
 */
public enum Direction {
    /** Upward movement: row decreases by 1. */
    UP(-1, 0),
    /** Downward movement: row increases by 1. */
    DOWN(1, 0),
    /** Leftward movement: column decreases by 1. */
    LEFT(0, -1),
    /** Rightward movement: column increases by 1. */
    RIGHT(0, 1);
}
```

-- Fields --

```java
/** Row offset for this direction (-1, 0, or 1). */
private final int rowOffset;

/** Column offset for this direction (-1, 0, or 1). */
private final int colOffset;
```

-- Methods --

```java
/**
 * Returns the row offset for movement in this direction.
 *
 * @return -1 for UP, 1 for DOWN, 0 otherwise
 */
public int rowOffset()

/**
 * Returns the column offset for movement in this direction.
 *
 * @return -1 for LEFT, 1 for RIGHT, 0 otherwise
 */
public int colOffset()

/**
 * Returns the opposite cardinal direction.
 *
 * @return UP↔DOWN, LEFT↔RIGHT
 */
public Direction opposite()
```

--------------------------------------------------------------------------------
Enum: backpackhero.model.RoomType
--------------------------------------------------------------------------------

```java
/**
 * Categorizes dungeon rooms by their gameplay function.
 * <p>
 * Each room type triggers specific interactions when the hero enters:
 * combat encounters, item acquisition, healing services, or floor progression.
 */
public enum RoomType {
    /** Passable room with no special event; used for navigation. */
    CORRIDOR,
    /** Contains an enemy that must be defeated to proceed. */
    ENEMY,
    /** Contains free loot that can be collected. */
    TREASURE,
    /** Shop where items can be purchased with gold. */
    MERCHANT,
    /** Provides healing services for a gold cost. */
    HEALER,
    /** Leads to the next dungeon floor. */
    EXIT,
    /** Random event room (reserved for future use). */
    SURPRISE,
    /** Blocked passage requiring a key (reserved for future use). */
    LOCKED_GATE
}
```

--------------------------------------------------------------------------------
Record: backpackhero.model.Shape
--------------------------------------------------------------------------------

```java
/**
 * Defines an immutable geometric pattern for item placement in the backpack.
 * <p>
 * Shapes are represented as boolean matrices indicating occupied cells.
 * Supports 90° clockwise rotation for inventory management flexibility.
 * Defensive copies ensure true immutability.
 *
 * @param width  number of columns in the pattern (must be positive)
 * @param height number of rows in the pattern (must be positive)
 * @param pattern 2D boolean array where {@code true} marks occupied cells
 * @throws IllegalArgumentException if dimensions are non-positive or inconsistent
 */
public record Shape(int width, int height, boolean[][] pattern) { }
```

-- Methods --

```java
/**
 * Returns a defensive copy of the pattern matrix.
 * <p>
 * Ensures external code cannot mutate the internal state.
 *
 * @return deep copy of the boolean pattern array
 */
@Override
public boolean[][] pattern()

/**
 * Creates a new shape rotated 90° clockwise.
 * <p>
 * Width and height are swapped in the resulting shape.
 *
 * @return a new rotated Shape instance
 */
public Shape rotate90()

/**
 * Creates a shape rotated by the specified number of quarter turns.
 *
 * @param quarterTurns number of 90° rotations (0–3 normalized via modulo)
 * @return a new Shape after applying rotations
 */
public Shape rotated(int quarterTurns)

/**
 * Computes the list of relative cell positions occupied by this shape.
 *
 * @return unmodifiable list of Position objects for each {@code true} cell
 */
public List<Position> getOccupiedPositions()
```

--------------------------------------------------------------------------------
Class: backpackhero.model.Hero
--------------------------------------------------------------------------------

```java
/**
 * Represents the player character with all combat stats, resources, and progression.
 * <p>
 * The hero is the central entity in gameplay: they take damage, gain protection,
 * spend energy and mana to use items, accumulate experience to level up,
 * and manage gold for purchases. All stat modifications enforce non-negative invariants.
 */
public final class Hero { }
```

-- Constants --

```java
/** Maximum hit points the hero can have. */
public static final int MAX_HP = 40;

/** Base energy available each turn (before modifiers). */
public static final int BASE_ENERGY = 3;
```

-- Fields --

```java
/** Current hit points; 0 means dead. */
private int hp = MAX_HP;

/** Temporary damage absorption reset each turn. */
private int protection = 0;

/** Actions available per turn; reset at turn start. */
private int energy = BASE_ENERGY;

/** Current experience level affecting XP thresholds. */
private int level = 1;

/** Accumulated experience toward next level. */
private int experience = 0;

/** Currency for merchant and healer purchases. */
private int gold = 0;

/** Current mana for magic item usage. */
private int mana = 0;

/** Maximum mana capacity derived from equipped ManaStones. */
private int maxMana = 0;

/** Tracks consecutive curse refusals for escalating damage. */
private int curseRefusals = 0;

/** Points available for backpack grid expansion. */
private int expansionPoints = 0;

/** Reference to the hero's inventory container. */
private Backpack backpack;
```

-- Constructors --

```java
/**
 * Creates a new hero with default stats at full health.
 */
public Hero()
```

-- Methods --

```java
/**
 * Returns current hit points.
 *
 * @return HP remaining (0 to MAX_HP)
 */
public int hp()

/**
 * Returns current protection (damage shield).
 *
 * @return temporary block points
 */
public int protection()

/**
 * Returns remaining energy for the current turn.
 *
 * @return available action points
 */
public int energy()

/**
 * Checks whether the hero is still alive.
 *
 * @return {@code true} if HP > 0
 */
public boolean isAlive()

/**
 * Resets hero stats for a new combat turn.
 * <p>
 * Energy is restored to BASE_ENERGY; protection is cleared.
 */
public void resetHeroTurn()

/**
 * Adds temporary protection points.
 *
 * @param amount block to add (must be non-negative)
 * @throws IllegalArgumentException if amount < 0
 */
public void addProtection(int amount)

/**
 * Clears all protection points.
 */
public void resetProtection()

/**
 * Applies incoming damage, absorbed first by protection then HP.
 * <p>
 * Damage exceeding protection overflows into HP. Neither value goes below 0.
 *
 * @param dmg damage to apply (must be non-negative)
 * @throws IllegalArgumentException if dmg < 0
 */
public void takeDamage(int dmg)

/**
 * Restores HP up to the maximum.
 *
 * @param amount health to restore (must be non-negative)
 * @throws IllegalArgumentException if amount < 0
 */
public void heal(int amount)

/**
 * Attempts to spend energy for an action.
 *
 * @param cost energy required
 * @return {@code true} if successful, {@code false} if insufficient energy
 * @throws IllegalArgumentException if cost < 0
 */
public boolean spendEnergy(int cost)

/**
 * Attempts to spend mana for a magical effect.
 *
 * @param cost mana required
 * @return {@code true} if successful, {@code false} if insufficient mana
 * @throws IllegalArgumentException if cost < 0
 */
public boolean spendMana(int cost)

/**
 * Sets the maximum mana capacity.
 * <p>
 * Current mana is capped to the new maximum if necessary.
 *
 * @param v new max mana (must be non-negative)
 * @throws IllegalArgumentException if v < 0
 */
public void setMaxMana(int v)

/**
 * Restores mana to maximum capacity.
 */
public void refillMana()

/**
 * Adds gold to the hero's reserves.
 *
 * @param amount gold to add (must be non-negative)
 * @throws IllegalArgumentException if amount < 0
 */
public void addGold(int amount)

/**
 * Attempts to spend gold.
 *
 * @param amount gold required
 * @return {@code true} if successful, {@code false} if insufficient gold
 * @throws IllegalArgumentException if amount < 0
 */
public boolean spendGold(int amount)

/**
 * Returns available backpack expansion points.
 *
 * @return points that can be spent to unlock grid cells
 */
public int getExpansionPoints()

/**
 * Spends one expansion point if available.
 *
 * @return {@code true} if a point was consumed
 */
public boolean spendExpansionPoint()

/**
 * Grants experience and triggers level-ups as thresholds are reached.
 * <p>
 * Each level requires {@code level × 10} XP. On level-up, 3–4 expansion points
 * are awarded randomly.
 *
 * @param xp experience to add (must be non-negative)
 * @throws IllegalArgumentException if xp < 0
 */
public void addExperience(int xp)

/**
 * Resets the curse refusal counter to zero.
 */
public void resetCurseRefusals()

/**
 * Increments and returns the curse refusal counter.
 *
 * @return updated refusal count
 */
public int incrementCurseRefusals()

/**
 * Refuses an incoming curse, taking escalating damage.
 * <p>
 * Damage equals the new refusal count (1st refusal = 1 dmg, 2nd = 2 dmg, etc.).
 */
public void refuseCurse()

/**
 * Returns current experience level.
 *
 * @return hero level (starts at 1)
 */
public int level()

/**
 * Returns accumulated experience toward next level.
 *
 * @return current XP
 */
public int experience()

/**
 * Returns current gold held.
 *
 * @return gold amount
 */
public int gold()

/**
 * Returns current mana.
 *
 * @return available mana
 */
public int mana()

/**
 * Returns maximum mana capacity.
 *
 * @return max mana
 */
public int maxMana()

/**
 * Returns the hero's backpack.
 *
 * @return associated Backpack instance
 */
public Backpack backpack()

/**
 * Assigns a backpack to the hero.
 *
 * @param bp the backpack (must not be null)
 * @throws NullPointerException if bp is null
 */
public void setBackpack(Backpack bp)
```

--------------------------------------------------------------------------------
Class: backpackhero.model.Backpack
--------------------------------------------------------------------------------

```java
/**
 * Grid-based inventory container for the hero's equipment.
 * <p>
 * The backpack uses a fixed 5×7 maximum grid with an expandable active zone
 * starting at 3×3. Equipment placement respects item shapes and grid bounds.
 * Supports gold stacking, curse insertion, and passive effect calculations.
 */
public final class Backpack { }
```

-- Constants --

```java
/** Initial active rows (default unlocked area). */
private static final int INITIAL_ROWS = 3;

/** Initial active columns (default unlocked area). */
private static final int INITIAL_COLS = 3;

/** Maximum grid rows. */
private static final int MAX_ROWS = 5;

/** Maximum grid columns. */
private static final int MAX_COLS = 7;
```

-- Fields --

```java
/** Equipment storage grid; null cells are empty. */
private final Equipment[][] grid;

/** Tracks which cells are unlocked for item placement. */
private final boolean[][] activeCells;

/** Maps equipment to their top-left anchor positions. */
private final Map<Equipment, Position> positions;
```

-- Constructors --

```java
/**
 * Creates a new backpack with the default 3×3 active zone.
 */
public Backpack()
```

-- Methods --

```java
/**
 * Returns the equipment at the specified cell, or null if empty.
 *
 * @param r row index
 * @param c column index
 * @return equipment occupying (r,c), or null if empty or out of bounds
 */
public Equipment equipmentAt(int r, int c)

/**
 * Checks whether a cell is within the active (unlocked) zone.
 *
 * @param r row index
 * @param c column index
 * @return {@code true} if the cell is active and within bounds
 */
public boolean isActiveCell(int r, int c)

/**
 * Unlocks a cell for item placement (used during level-up).
 *
 * @param r row index
 * @param c column index
 */
public void activateCell(int r, int c)

/**
 * Checks whether a cell is adjacent to at least one active cell.
 * <p>
 * Used to validate expansion choices during level-up.
 *
 * @param r row index
 * @param c column index
 * @return {@code true} if orthogonally adjacent to an active cell
 */
public boolean isAdjacentToActive(int r, int c)

/**
 * Returns the maximum number of rows in the grid.
 *
 * @return MAX_ROWS (5)
 */
public int maxRows()

/**
 * Returns the maximum number of columns in the grid.
 *
 * @return MAX_COLS (7)
 */
public int maxCols()

/**
 * Attempts to place equipment at the specified position.
 * <p>
 * Gold items are automatically merged with existing stacks if present.
 *
 * @param equipment item to place (must not be null)
 * @param row       top-left row position
 * @param col       top-left column position
 * @return {@code true} if placement succeeded
 * @throws NullPointerException if equipment is null
 */
public boolean addEquipment(Equipment equipment, int row, int col)

/**
 * Attempts to merge gold with an existing stack in the backpack.
 *
 * @param amount gold to add
 * @return {@code true} if merged with an existing gold stack
 */
public boolean collectGold(int amount)

/**
 * Checks whether an equipment can be placed at the given position.
 * <p>
 * Validates that all occupied cells are active and empty.
 *
 * @param equipment item to check
 * @param row       top-left row position
 * @param col       top-left column position
 * @return {@code true} if placement is valid
 */
public boolean canPlaceEquipment(Equipment equipment, int row, int col)

/**
 * Removes an equipment from the backpack, freeing its cells.
 *
 * @param equipment item to remove (must not be null)
 * @throws NullPointerException if equipment is null
 */
public void removeEquipment(Equipment equipment)

/**
 * Returns the anchor position of an equipment.
 *
 * @param equipment item to locate
 * @return top-left Position, or null if not found
 */
public Position getPosition(Equipment equipment)

/**
 * Recalculates hero passives based on equipped items.
 * <p>
 * Currently computes max mana from all equipped ManaStones.
 *
 * @param hero hero to update (must not be null)
 * @throws NullPointerException if hero is null
 */
public void applyPassivesTo(Hero hero)

/**
 * Force-inserts a curse at the specified position.
 * <p>
 * Overwrites colliding non-curse items. Fails if a curse would be overwritten
 * or the position is out of bounds.
 *
 * @param curse curse to insert
 * @param row   target row
 * @param col   target column
 * @return {@code true} if the curse was placed
 */
public boolean insertCurse(Curse curse, int row, int col)

/**
 * Returns the total gold amount in the backpack.
 *
 * @return sum of all gold stacks (0 if none)
 */
public int getGoldAmount()

/**
 * Attempts to pay a gold cost from the backpack.
 *
 * @param amount gold required
 * @return {@code true} if payment succeeded
 */
public boolean payGold(int amount)

/**
 * Returns an unmodifiable snapshot of all equipment in the backpack.
 *
 * @return list of current equipment
 */
public List<Equipment> getEquipments()
```

--------------------------------------------------------------------------------
Class: backpackhero.model.Combat
--------------------------------------------------------------------------------

```java
/**
 * Manages a single combat encounter between the hero and an enemy.
 * <p>
 * Handles turn sequencing, damage routing, XP awards on kills, and curse delivery.
 * Combat ends when either combatant's HP reaches zero.
 */
public final class Combat { }
```

-- Fields --

```java
/** The player character. */
private final Hero hero;

/** The opponent. */
private final Enemy enemy;
```

-- Constructors --

```java
/**
 * Initializes a combat encounter.
 * <p>
 * Resets hero turn state, refills mana, clears enemy protection, and
 * has the enemy plan its first action (telegraph).
 *
 * @param hero  the player (must not be null)
 * @param enemy the opponent (must not be null)
 * @throws NullPointerException if either argument is null
 */
public Combat(Hero hero, Enemy enemy)
```

-- Methods --

```java
/**
 * Returns the hero in this combat.
 *
 * @return the Hero instance
 */
public Hero hero()

/**
 * Returns the enemy in this combat.
 *
 * @return the Enemy instance
 */
public Enemy enemy()

/**
 * Deals damage from the hero's side (via items or abilities).
 * <p>
 * Awards XP if the enemy dies from this damage. Does not consume resources.
 *
 * @param dmg damage to deal (must be non-negative)
 * @throws IllegalArgumentException if dmg < 0
 */
public void heroDealDamage(int dmg)

/**
 * Ends the hero's turn and executes the enemy's planned action.
 * <p>
 * After execution, the enemy plans its next action and the hero's turn resets.
 *
 * @return a Curse if the enemy's action was CURSE, otherwise null
 */
public Curse endHeroTurnAndPlayEnemy()

/**
 * Checks whether combat has concluded.
 *
 * @return {@code true} if either combatant is dead
 */
public boolean finished()
```

--------------------------------------------------------------------------------
Class: backpackhero.model.Room
--------------------------------------------------------------------------------

```java
/**
 * Represents a single room in a dungeon floor with type, position, and connections.
 * <p>
 * Rooms may contain enemies, shop inventory, or treasure depending on type.
 * Door connections are stored per cardinal direction.
 */
public class Room { }
```

-- Fields --

```java
/** Determines room behavior on entry. */
private RoomType type;

/** Enemies present in combat rooms. */
private List<Enemy> enemies;

/** Whether the hero has entered this room. */
private boolean visited;

/** Grid coordinates of this room. */
private Position position;

/** Door states indexed by Direction ordinal [UP, DOWN, LEFT, RIGHT]. */
private boolean[] doors;

/** Items available for purchase or pickup. */
private List<Equipment> shopInventory;
```

-- Constructors --

```java
/**
 * Creates a room of the given type at the specified position.
 * <p>
 * All doors start closed.
 *
 * @param type     the room category
 * @param position grid location
 */
public Room(RoomType type, Position position)
```

-- Methods --

```java
/**
 * Sets all four door states at once.
 *
 * @param up    UP door open
 * @param down  DOWN door open
 * @param left  LEFT door open
 * @param right RIGHT door open
 */
public void setDoors(boolean up, boolean down, boolean left, boolean right)

/**
 * Sets a specific door's state.
 *
 * @param dir  direction
 * @param open whether the door is open
 */
public void setDoor(Direction dir, boolean open)

/**
 * Checks whether a door exists in the given direction.
 *
 * @param dir direction to check
 * @return {@code true} if the door is open
 */
public boolean hasDoor(Direction dir)

/**
 * Adds an enemy to this room.
 *
 * @param enemy enemy to add
 */
public void addEnemy(Enemy enemy)

/**
 * Returns this room's type.
 *
 * @return the RoomType
 */
public RoomType getType()

/**
 * Returns a copy of the enemy list.
 *
 * @return list of enemies
 */
public List<Enemy> getEnemies()

/**
 * Checks whether the hero has visited this room.
 *
 * @return {@code true} if visited
 */
public boolean isVisited()

/**
 * Marks the room as visited or not.
 *
 * @param visited new visited state
 */
public void setVisited(boolean visited)

/**
 * Returns this room's grid position.
 *
 * @return the Position
 */
public Position getPosition()

/**
 * Returns the shop/treasure inventory.
 *
 * @return list of available equipment
 */
public List<Equipment> getShopInventory()

/**
 * Sets the shop/treasure inventory.
 *
 * @param inventory items to offer
 */
public void setShopInventory(List<Equipment> inventory)
```

--------------------------------------------------------------------------------
Class: backpackhero.model.Floor
--------------------------------------------------------------------------------

```java
/**
 * Represents a dungeon floor containing a grid of interconnected rooms.
 * <p>
 * Uses hardcoded layouts (3 variations) based on floor number.
 * Provides pathfinding for movement validation through corridors.
 */
public class Floor { }
```

-- Constants --

```java
/** Maximum rows in the floor grid. */
private static final int MAX_ROWS = 5;

/** Maximum columns in the floor grid. */
private static final int MAX_COLS = 11;
```

-- Fields --

```java
/** 2D grid of rooms (null for empty cells). */
private Room[][] grid;

/** All rooms on this floor. */
private List<Room> rooms;

/** The room the hero is currently in. */
private Room currentRoom;

/** Ordinal number of this floor (1-indexed). */
private int floorNumber;
```

-- Constructors --

```java
/**
 * Generates a floor with the specified level number.
 * <p>
 * Layout cycles through 3 patterns based on floor number.
 *
 * @param floorNumber the floor's ordinal (1, 2, 3, ...)
 */
public Floor(int floorNumber)
```

-- Methods --

```java
/**
 * Checks whether movement to the target cell is possible.
 * <p>
 * Uses BFS to find a path through corridor rooms.
 *
 * @param targetRow destination row
 * @param targetCol destination column
 * @return {@code true} if the room is reachable
 */
public boolean canMoveTo(int targetRow, int targetCol)

/**
 * Attempts to move the hero to the specified room.
 * <p>
 * Marks the destination as visited if movement succeeds.
 *
 * @param row target row
 * @param col target column
 * @return {@code true} if movement succeeded
 */
public boolean moveToRoom(int row, int col)

/**
 * Returns the room the hero is currently in.
 *
 * @return current Room
 */
public Room getCurrentRoom()

/**
 * Returns all rooms on this floor.
 *
 * @return copy of the room list
 */
public List<Room> getRooms()

/**
 * Returns the raw grid array.
 *
 * @return 2D Room array (may contain nulls)
 */
public Room[][] getGrid()

/**
 * Replaces the current room with a visited corridor.
 * <p>
 * Used after combat to "clear" enemy rooms.
 */
public void clearCurrentRoom()

/**
 * Returns this floor's number.
 *
 * @return floor number (1-indexed)
 */
public int getFloorNumber()
```

--------------------------------------------------------------------------------
Class: backpackhero.model.Dungeon
--------------------------------------------------------------------------------

```java
/**
 * Container for multiple sequential dungeon floors.
 * <p>
 * Manages floor progression as the hero advances through the game.
 */
public class Dungeon { }
```

-- Fields --

```java
/** All floors in the dungeon. */
private List<Floor> floors;

/** Index of the current floor (0-indexed). */
private int currentFloorIndex;
```

-- Constructors --

```java
/**
 * Creates a dungeon with the specified number of floors.
 *
 * @param numFloors total floor count
 */
public Dungeon(int numFloors)
```

-- Methods --

```java
/**
 * Returns the floor the hero is currently on.
 *
 * @return current Floor
 */
public Floor getCurrentFloor()

/**
 * Advances to the next floor if available.
 *
 * @return {@code true} if advancement succeeded
 */
public boolean goToNextFloor()

/**
 * Checks whether the current floor is the final one.
 *
 * @return {@code true} if on the last floor
 */
public boolean isLastFloor()

/**
 * Returns the current floor index (0-indexed).
 *
 * @return floor index
 */
public int getCurrentFloorIndex()
```

--------------------------------------------------------------------------------
Class: backpackhero.model.Randoms
--------------------------------------------------------------------------------

```java
/**
 * Centralized random number generator for reproducible gameplay.
 * <p>
 * All randomness in the game should flow through this utility to enable
 * seed-based replays for testing or streaming consistency.
 */
public final class Randoms { }
```

-- Fields --

```java
/** Shared Random instance for all randomness. */
private static final Random RNG = new Random();
```

-- Methods --

```java
/**
 * Sets the seed for reproducible random sequences.
 * <p>
 * Call at application startup for deterministic runs.
 *
 * @param seed the random seed
 */
public static void setSeed(long seed)

/**
 * Returns a random integer in [0, bound).
 *
 * @param bound exclusive upper bound
 * @return random int, or 0 if bound ≤ 0
 */
public static int nextInt(int bound)

/**
 * Returns a random double in [0.0, 1.0).
 *
 * @return random double
 */
public static double nextDouble()

/**
 * Selects an index based on weighted probabilities.
 *
 * @param weights non-negative weight for each index
 * @return selected index
 * @throws IllegalArgumentException if weights is null, empty, contains negatives, or all zeros
 */
public static int pickWeightedIndex(int[] weights)
```

--------------------------------------------------------------------------------
Class: backpackhero.model.LootTable
--------------------------------------------------------------------------------

```java
/**
 * Weighted random item generator for different game contexts.
 * <p>
 * Provides separate loot tables for shop (with prices), treasure (free),
 * and combat drops (free). Each context has its own item pool and weights.
 * Items are immutable templates; new instances are created on each draw.
 */
public final class LootTable { }
```

-- Nested Records --

```java
/**
 * Represents a purchasable item with its drop weight and gold price.
 * <p>
 * Used exclusively for merchant shop inventory generation.
 *
 * @param item   the item template
 * @param weight probability weight for random selection
 * @param price  gold cost to purchase
 */
public record ShopItem(Item item, int weight, int price) { }

/**
 * Represents a free loot item with its drop weight.
 * <p>
 * Used for treasure room and combat drop generation.
 *
 * @param item   the item template
 * @param weight probability weight for random selection
 */
private record LootEntry(Item item, int weight) { }
```

-- Static Fields --

```java
/** Shop items: higher quality equipment with prices (Iron/Gold Sword, Armor, etc.). */
private static final List<ShopItem> SHOP_ENTRIES;

/** Treasure items: mid-tier equipment, free (Wooden Sword, Leather Armor, etc.). */
private static final List<LootEntry> TREASURE_ENTRIES;

/** Combat drop items: basic rewards (Gold, Small Potions, Wooden equipment). */
private static final List<LootEntry> COMBAT_ENTRIES;
```

-- Methods --

```java
/**
 * Draws random items from the shop loot table WITH prices.
 * <p>
 * Returns ShopItem records containing both the item and its price.
 * Duplicates are possible across draws.
 *
 * @param count number of items to offer (minimum 1)
 * @return list of randomly selected ShopItems with prices
 */
public static List<ShopItem> offerShop(int count)

/**
 * Draws random items from the treasure loot table (free).
 * <p>
 * Returns Item instances directly without pricing.
 *
 * @param count number of items to offer (minimum 1)
 * @return list of randomly selected items
 */
public static List<Item> offerTreasure(int count)

/**
 * Draws random items from the combat drop loot table (free).
 * <p>
 * Typically includes gold, potions, and basic equipment.
 * Called after defeating an enemy to generate rewards.
 *
 * @param count number of items to offer (minimum 1)
 * @return list of randomly selected items
 */
public static List<Item> offerCombat(int count)
```

================================================================================
PACKAGE: backpackhero.model.enemy
================================================================================

--------------------------------------------------------------------------------
Enum: backpackhero.model.enemy.EnemyAction
--------------------------------------------------------------------------------

```java
/**
 * Enumerates the possible actions an enemy can perform during their turn.
 */
public enum EnemyAction {
    /** Deals damage to the hero. */
    ATTACK,
    /** Gains protection (shield). */
    DEFEND,
    /** Attempts to place a curse in the hero's backpack. */
    CURSE
}
```

--------------------------------------------------------------------------------
Class: backpackhero.model.enemy.Enemy
--------------------------------------------------------------------------------

```java
/**
 * Represents an enemy combatant with stats, action patterns, and state.
 * <p>
 * Enemies telegraph their next action, allowing tactical counterplay.
 * Action selection uses weighted randomness for varied but predictable behavior.
 */
public final class Enemy { }
```

-- Fields --

```java
/** Display name. */
private final String name;

/** Maximum hit points. */
private final int maxHp;

/** Damage dealt on ATTACK action. */
private final int attackDamage;

/** Protection gained on DEFEND action. */
private final int defendBlock;

/** Experience awarded on death. */
private final int xpReward;

/** Action selection weights (e.g., {ATTACK=3, DEFEND=2, CURSE=1}). */
private final Map<EnemyAction, Integer> actionWeights;

/** Current hit points. */
private int currentHp;

/** Current protection points. */
private int protection;

/** The action the enemy will execute this turn. */
private EnemyAction plannedAction;
```

-- Constructors --

```java
/**
 * Creates an enemy with the specified attributes.
 *
 * @param name          display name (must not be null)
 * @param maxHp         maximum HP (must be positive)
 * @param attackDamage  attack damage (must be non-negative)
 * @param defendBlock   block on defend (must be non-negative)
 * @param xpReward      XP on death (must be positive)
 * @param actionWeights action probabilities (must not be null or empty)
 * @throws NullPointerException     if name or actionWeights is null
 * @throws IllegalArgumentException if stats are invalid or weights are malformed
 */
public Enemy(String name, int maxHp, int attackDamage, int defendBlock,
             int xpReward, Map<EnemyAction, Integer> actionWeights)
```

-- Methods --

```java
/**
 * Returns the enemy's display name.
 *
 * @return name
 */
public String getName()

/**
 * Returns maximum HP.
 *
 * @return max HP
 */
public int maxHp()

/**
 * Returns current HP.
 *
 * @return current HP
 */
public int hp()

/**
 * Returns current protection.
 *
 * @return block points
 */
public int protection()

/**
 * Returns attack damage value.
 *
 * @return damage on ATTACK
 */
public int getAttackDamage()

/**
 * Returns defend block value.
 *
 * @return protection on DEFEND
 */
public int getDefendBlock()

/**
 * Returns XP awarded on death.
 *
 * @return experience points
 */
public int getXpReward()

/**
 * Checks whether the enemy is alive.
 *
 * @return {@code true} if HP > 0
 */
public boolean isAlive()

/**
 * Returns the telegraphed action for this turn.
 *
 * @return planned EnemyAction, or null if not yet planned
 */
public EnemyAction getPlannedAction()

/**
 * Randomly selects the next action based on weights.
 */
public void planNextAction()

/**
 * Executes the planned action against the hero.
 * <p>
 * Resets protection before acting. Returns a Curse if the action was CURSE.
 *
 * @param hero the target (must not be null)
 * @return Curse if applicable, otherwise null
 * @throws NullPointerException  if hero is null
 * @throws IllegalStateException if no action was planned
 */
public Curse executeAction(Hero hero)

/**
 * Applies damage to the enemy, absorbed first by protection.
 *
 * @param dmg damage to apply (must be non-negative)
 * @throws IllegalArgumentException if dmg < 0
 */
public void takeDamage(int dmg)

/**
 * Clears all protection points.
 */
public void resetProtection()

/**
 * Adds protection points.
 *
 * @param amount block to add (must be non-negative)
 * @throws IllegalArgumentException if amount < 0
 */
public void addProtection(int amount)
```

--------------------------------------------------------------------------------
Class: backpackhero.model.enemy.Ratwolf
--------------------------------------------------------------------------------

```java
/**
 * Factory for creating Ratwolf enemies.
 * <p>
 * Standard mid-tier enemy with balanced attack, defense, and curse capabilities.
 * Stats: 20 HP, 8 ATK, 8 DEF, 12 XP.
 * Action weights: ATTACK=3, DEFEND=2, CURSE=1.
 */
public final class Ratwolf { }
```

-- Methods --

```java
/**
 * Creates a new Ratwolf enemy instance.
 *
 * @return freshly spawned Ratwolf
 */
public static Enemy spawn()
```

--------------------------------------------------------------------------------
Class: backpackhero.model.enemy.SmallRatwolf
--------------------------------------------------------------------------------

```java
/**
 * Factory for creating Small Ratwolf enemies.
 * <p>
 * Weaker variant lacking curse capability.
 * Stats: 12 HP, 5 ATK, 6 DEF, 5 XP.
 * Action weights: ATTACK=1, DEFEND=1.
 */
public final class SmallRatwolf { }
```

-- Methods --

```java
/**
 * Creates a new Small Ratwolf enemy instance.
 *
 * @return freshly spawned Small Ratwolf
 */
public static Enemy spawn()
```

================================================================================
PACKAGE: backpackhero.model.item
================================================================================

--------------------------------------------------------------------------------
Interface: backpackhero.model.item.Item
--------------------------------------------------------------------------------

```java
/**
 * Sealed interface for all backpack items.
 * <p>
 * Items are immutable data definitions containing stats, shape, and usage costs.
 * Rotation and position state is managed externally by {@link Equipment}.
 * The sealed hierarchy enables exhaustive pattern matching in switch expressions.
 *
 * @permits Sword, Shield, Dart, MagicStuff, ManaStone, Armor, Gold, Curse, Hatchet, HealthPotion
 */
public sealed interface Item
    permits Sword, Shield, Dart, MagicStuff, ManaStone, Armor, Gold, Curse, Hatchet, HealthPotion { }
```

-- Methods --

```java
/**
 * Indicates whether this item can be actively used during combat.
 *
 * @return {@code true} for usable items (weapons, potions), {@code false} for passives
 */
boolean isUsable()

/**
 * Returns the geometric shape of this item for backpack placement.
 *
 * @return the item's Shape
 */
Shape getShape()

/**
 * Returns the energy cost to use this item.
 *
 * @return energy required (0 for free or passive items)
 */
int getEnergyCost()

/**
 * Returns the mana cost to use this item.
 *
 * @return mana required (0 for non-magical items)
 */
int getManaCost()

/**
 * Returns the display name of this item.
 *
 * @return item name
 */
String getName()

/**
 * Indicates whether the item can be rotated in the inventory.
 *
 * @return {@code true} by default, {@code false} for curses
 */
default boolean canRotate()

/**
 * Executes the item's effect during combat.
 * <p>
 * Checks resource costs, pays them, and applies damage or block.
 * Default implementation uses pattern matching on the sealed subtypes.
 *
 * @param combat the current combat context (must not be null)
 * @param hero   the hero using the item (must not be null)
 * @return {@code true} if the item had an effect
 * @throws NullPointerException if either argument is null
 */
default boolean use(Combat combat, Hero hero)
```

--------------------------------------------------------------------------------
Record: backpackhero.model.item.Equipment
--------------------------------------------------------------------------------

```java
/**
 * Wraps an Item with mutable rotational state for backpack placement.
 * <p>
 * Position is managed by {@link Backpack}; this record only tracks rotation (0–3 turns).
 *
 * @param item     the underlying item (must not be null)
 * @param rotation current rotation in quarter turns (0–3)
 * @throws NullPointerException     if item is null
 * @throws IllegalArgumentException if rotation is outside [0, 3]
 */
public record Equipment(Item item, int rotation) { }
```

-- Methods --

```java
/**
 * Returns the item's shape after applying current rotation.
 *
 * @return rotated Shape
 */
public Shape getCurrentShape()

/**
 * Creates a new Equipment with the specified rotation.
 *
 * @param newRotation rotation in quarter turns (0–3)
 * @return new Equipment instance
 */
public Equipment withRotation(int newRotation)

/**
 * Creates a new Equipment rotated 90° clockwise.
 *
 * @return rotated Equipment
 */
public Equipment rotate()
```

--------------------------------------------------------------------------------
Record: backpackhero.model.item.Sword
--------------------------------------------------------------------------------

```java
/**
 * Melee weapon dealing direct damage to enemies.
 * <p>
 * Shape: 1×3 vertical column.
 *
 * @param name       display name
 * @param damage     damage dealt per use (must be positive)
 * @param energyCost energy required (must be non-negative)
 * @throws IllegalArgumentException if damage ≤ 0 or energyCost < 0
 */
public record Sword(String name, int damage, int energyCost) implements Item { }
```

-- Methods --

```java
/**
 * Returns the damage value.
 *
 * @return base damage
 */
public int damage()
```

--------------------------------------------------------------------------------
Record: backpackhero.model.item.Shield
--------------------------------------------------------------------------------

```java
/**
 * Defensive item providing protection (block).
 * <p>
 * Shape: 2×2 square.
 *
 * @param name       display name
 * @param defense    protection gained per use (must be positive)
 * @param energyCost energy required (must be non-negative)
 * @throws IllegalArgumentException if defense ≤ 0 or energyCost < 0
 */
public record Shield(String name, int defense, int energyCost) implements Item { }
```

--------------------------------------------------------------------------------
Record: backpackhero.model.item.Dart
--------------------------------------------------------------------------------

```java
/**
 * Ranged weapon for quick strikes.
 * <p>
 * Shape: 1×2 vertical.
 * Energy Cost: 1.
 *
 * @param damage damage dealt (must be positive)
 * @throws IllegalArgumentException if damage ≤ 0
 */
public record Dart(int damage) implements Item { }
```

--------------------------------------------------------------------------------
Record: backpackhero.model.item.Hatchet
--------------------------------------------------------------------------------

```java
/**
 * Melee weapon with conditional damage based on armor presence.
 * <p>
 * Deals reduced damage if an Armor item is equipped.
 * Shape: 1×2 vertical.
 * Energy Cost: 1.
 *
 * @param damage          normal damage (must be positive)
 * @param damageWithArmor reduced damage when armor is equipped (must be non-negative)
 * @throws IllegalArgumentException if damage ≤ 0 or damageWithArmor < 0
 */
public record Hatchet(int damage, int damageWithArmor) implements Item { }
```

--------------------------------------------------------------------------------
Record: backpackhero.model.item.Armor
--------------------------------------------------------------------------------

```java
/**
 * Passive item providing ongoing defensive benefits.
 * <p>
 * Not directly usable; affects other items (e.g., Hatchet damage penalty).
 * Shape: L-shaped (2×2 with one corner empty).
 *
 * @param name    display name
 * @param defense passive defense value (must be positive)
 * @throws IllegalArgumentException if defense ≤ 0
 */
public record Armor(String name, int defense) implements Item { }
```

-- Methods --

```java
/**
 * Returns the passive defense value.
 *
 * @return defense stat
 */
public int getDefense()
```

--------------------------------------------------------------------------------
Record: backpackhero.model.item.MagicStuff
--------------------------------------------------------------------------------

```java
/**
 * Magical weapon consuming mana instead of energy.
 * <p>
 * Shape: L-shaped (2×2 with one corner empty).
 * Mana Cost: 2.
 *
 * @param att      attack damage
 * @param attBonus bonus attack (reserved)
 * @param def      defense value (reserved)
 * @param defBonus bonus defense (reserved)
 * @param heal     healing amount (reserved)
 * @param hpBonus  bonus HP (reserved)
 * @throws IllegalArgumentException if att, def, or heal is negative
 */
public record MagicStuff(int att, int attBonus, int def, int defBonus,
                          int heal, int hpBonus) implements Item { }
```

--------------------------------------------------------------------------------
Record: backpackhero.model.item.ManaStone
--------------------------------------------------------------------------------

```java
/**
 * Passive item that increases the hero's maximum mana.
 * <p>
 * Not directly usable; detected by {@link Backpack#applyPassivesTo(Hero)}.
 * Shape: 1×1 single cell.
 *
 * @param manaProvided mana capacity granted (must be positive)
 * @throws IllegalArgumentException if manaProvided ≤ 0
 */
public record ManaStone(int manaProvided) implements Item { }
```

--------------------------------------------------------------------------------
Record: backpackhero.model.item.HealthPotion
--------------------------------------------------------------------------------

```java
/**
 * Consumable item that restores hero HP.
 * <p>
 * Shape: 1×1 single cell.
 * Energy Cost: 1.
 *
 * @param name       display name
 * @param healAmount HP restored (must be positive)
 * @throws IllegalArgumentException if healAmount ≤ 0
 */
public record HealthPotion(String name, int healAmount) implements Item { }
```

-- Methods --

```java
/**
 * Returns the amount of HP restored.
 *
 * @return heal value
 */
public int healAmount()
```

--------------------------------------------------------------------------------
Class: backpackhero.model.item.Gold
--------------------------------------------------------------------------------

```java
/**
 * Stackable currency item for purchases.
 * <p>
 * Multiple Gold items merge into a single stack in the backpack.
 * Shape: 1×1 single cell.
 */
public final class Gold implements Item { }
```

-- Fields --

```java
/** Stack size. */
private final int amount;
```

-- Constructors --

```java
/**
 * Creates a gold stack.
 *
 * @param amount stack size (must be positive)
 * @throws IllegalArgumentException if amount ≤ 0
 */
public Gold(int amount)
```

-- Methods --

```java
/**
 * Returns the gold amount in this stack.
 *
 * @return gold count
 */
public int getAmount()
```

--------------------------------------------------------------------------------
Record: backpackhero.model.item.Curse
--------------------------------------------------------------------------------

```java
/**
 * Debuff item forced into the backpack by enemy curse actions.
 * <p>
 * Occupies space and cannot be rotated or moved normally.
 * Typically requires specific conditions to remove.
 *
 * @param curseShape the geometric pattern of this curse
 */
public record Curse(Shape curseShape) implements Item { }
```

-- Methods --

```java
/**
 * Curses cannot be rotated.
 *
 * @return {@code false} always
 */
@Override
public boolean canRotate()
```

================================================================================
PACKAGE: backpackhero.ui
================================================================================

--------------------------------------------------------------------------------
Enum: backpackhero.ui.Result
--------------------------------------------------------------------------------

```java
/**
 * Return values for UI loops indicating navigation intent.
 */
enum Result {
    /** Stay in current screen/loop. */
    CONTINUE,
    /** Exit application. */
    QUIT,
    /** Proceed to the next dungeon floor. */
    NEXT_FLOOR,
    /** Cancel current action (reserved). */
    CANCEL
}
```

--------------------------------------------------------------------------------
Record: backpackhero.ui.FloatingItem
--------------------------------------------------------------------------------

```java
/**
 * Represents an item temporarily displaced from the backpack grid.
 * <p>
 * Used when items are picked up or cannot be immediately placed back.
 * Stores both the equipment and its intended grid position.
 *
 * @param equipment the held equipment
 * @param row       intended row position
 * @param col       intended column position
 */
public record FloatingItem(Equipment equipment, int row, int col) { }
```

-- Methods --

```java
/**
 * Checks if a click at grid coordinates hits this floating item.
 *
 * @param clickRow clicked row
 * @param clickCol clicked column
 * @return {@code true} if the click overlaps any occupied cell
 */
public boolean containsClick(int clickRow, int clickCol)
```

--------------------------------------------------------------------------------
Class: backpackhero.ui.ItemManagementState
--------------------------------------------------------------------------------

```java
/**
 * Shared mutable state for item drag-and-drop operations across views.
 * <p>
 * Tracks the currently held item, its origin (backpack or external source),
 * pointer position, and any floating items awaiting placement.
 * Used by {@link TreasureView}, {@link MerchantView}, and {@link InventoryView}.
 */
public final class ItemManagementState { }
```

-- Fields --

```java
/** The item currently being dragged, or null if none. */
Equipment heldItem;

/** True if the held item comes from an external source (shop, treasure) rather than backpack. */
boolean heldItemFromExternal;

/** Original row position if item was picked up from backpack. */
int originalRow;

/** Original column position if item was picked up from backpack. */
int originalCol;

/** Current pointer X coordinate. */
int pointerX;

/** Current pointer Y coordinate. */
int pointerY;

/** Items that cannot fit in the backpack yet (awaiting placement). */
final List<FloatingItem> floatingItems;
```

-- Methods --

```java
/**
 * Returns the currently held item.
 *
 * @return held Equipment, or null if none
 */
public Equipment getHeldItem()

/**
 * Sets the held item.
 *
 * @param item Equipment to hold
 */
public void setHeldItem(Equipment item)

/**
 * Checks whether the held item originated from an external source.
 *
 * @return {@code true} if from shop/treasure, {@code false} if from backpack
 */
public boolean isHeldItemFromExternal()

/**
 * Sets the external origin flag.
 *
 * @param fromExternal true if item is from external source
 */
public void setHeldItemFromExternal(boolean fromExternal)

/**
 * Returns the original row if item was from backpack.
 *
 * @return row index
 */
public int getOriginalRow()

/**
 * Returns the original column if item was from backpack.
 *
 * @return column index
 */
public int getOriginalCol()

/**
 * Sets the original backpack position for cancel/undo.
 *
 * @param row original row
 * @param col original column
 */
public void setOriginalPosition(int row, int col)

/**
 * Returns current pointer X coordinate.
 *
 * @return x position
 */
public int getPointerX()

/**
 * Returns current pointer Y coordinate.
 *
 * @return y position
 */
public int getPointerY()

/**
 * Updates pointer position.
 *
 * @param x new x coordinate
 * @param y new y coordinate
 */
public void setPointerPosition(int x, int y)

/**
 * Returns the list of floating items.
 *
 * @return mutable list of FloatingItems
 */
public List<FloatingItem> getFloatingItems()

/**
 * Clears the held item (sets to null).
 */
public void clearHeldItem()
```

--------------------------------------------------------------------------------
Record: backpackhero.ui.BackpackView
--------------------------------------------------------------------------------

```java
/**
 * View component for rendering the hero's backpack grid.
 * <p>
 * Handles coordinate conversion between screen pixels and grid cells,
 * and draws the grid with equipped items.
 *
 * @param xOrigin    left edge of the view area
 * @param yOrigin    top edge of the view area
 * @param height     total height in pixels
 * @param width      total width in pixels
 * @param squareSize pixel size of each cell
 * @throws IllegalArgumentException if dimensions are non-positive
 */
public record BackpackView(int xOrigin, int yOrigin, int height, int width, int squareSize) { }
```

-- Methods --

```java
/**
 * Factory method to create a BackpackView sized for a given backpack.
 *
 * @param xOrigin  x-coordinate of top-left corner
 * @param yOrigin  y-coordinate of top-left corner
 * @param length   total available height
 * @param backpack the backpack model
 * @return configured BackpackView
 */
public static BackpackView initBackpackGraphics(int xOrigin, int yOrigin,
                                                  int length, Backpack backpack)

/**
 * Returns the cell size in pixels.
 *
 * @return pixel dimension of one cell
 */
public int cellSize()

/**
 * Converts column index to x-coordinate.
 *
 * @param column column index
 * @return left x-coordinate of the column
 */
public int xFromColumn(int column)

/**
 * Converts row index to y-coordinate.
 *
 * @param row row index
 * @return top y-coordinate of the row
 */
public int yFromRow(int row)

/**
 * Converts y-coordinate to row index.
 *
 * @param y pixel y-coordinate
 * @return row index
 * @throws IllegalArgumentException if y is outside the view
 */
public int rowFromY(int y)

/**
 * Converts x-coordinate to column index.
 *
 * @param x pixel x-coordinate
 * @return column index
 * @throws IllegalArgumentException if x is outside the view
 */
public int columnFromX(int x)

/**
 * Renders the backpack grid and items.
 *
 * @param graphics Graphics2D context
 * @param backpack the backpack model
 */
public void draw(Graphics2D graphics, Backpack backpack)

/**
 * Static utility to render via ApplicationContext.
 *
 * @param context  Zen5 application context
 * @param backpack the backpack model
 * @param view     the view instance
 */
public static void draw(ApplicationContext context, Backpack backpack, BackpackView view)

/**
 * Returns an appropriate color for an item type.
 *
 * @param item the item
 * @return corresponding display color
 */
public static Color colorFor(Item item)
```

--------------------------------------------------------------------------------
Record: backpackhero.ui.FloorView
--------------------------------------------------------------------------------

```java
/**
 * View component for rendering a dungeon floor map.
 * <p>
 * Displays rooms as colored shapes with door connections.
 * Highlights the current room.
 *
 * @param xOrigin    left edge
 * @param yOrigin    top edge
 * @param height     total height in pixels
 * @param width      total width in pixels
 * @param squareSize pixel size of each room cell
 */
public record FloorView(int xOrigin, int yOrigin, int height, int width, int squareSize) { }
```

-- Methods --

```java
/**
 * Factory method to create a FloorView for a floor.
 *
 * @param xOrigin   x-coordinate origin
 * @param yOrigin   y-coordinate origin
 * @param maxWidth  maximum available width
 * @param maxHeight maximum available height
 * @param floor     the floor model
 * @return configured FloorView
 */
public static FloorView initFloorGraphics(int xOrigin, int yOrigin,
                                           int maxWidth, int maxHeight, Floor floor)

/**
 * Converts y-coordinate to row index.
 *
 * @param y pixel y-coordinate
 * @return row index
 * @throws IllegalArgumentException if y is outside the view
 */
public int rowFromY(int y)

/**
 * Converts x-coordinate to column index.
 *
 * @param x pixel x-coordinate
 * @return column index
 * @throws IllegalArgumentException if x is outside the view
 */
public int columnFromX(int x)

/**
 * Returns the inventory button bounds.
 *
 * @param width  screen width
 * @param height screen height
 * @return button rectangle
 */
public static Rectangle2D.Float getInventoryButton(int width, int height)

/**
 * Static utility to render via ApplicationContext.
 *
 * @param ctx   Zen5 application context
 * @param floor the floor model
 * @param view  the view instance
 */
public static void draw(ApplicationContext ctx, Floor floor, FloorView view)
```

--------------------------------------------------------------------------------
Class: backpackhero.ui.CombatView
--------------------------------------------------------------------------------

```java
/**
 * Manages the combat screen UI, including backpack display, HUD, and input handling.
 * <p>
 * Handles item usage, end-turn logic, and curse resolution flow.
 */
public class CombatView { }
```

-- Methods --

```java
/**
 * Runs the main combat loop until the encounter ends.
 *
 * @param context Zen5 application context
 * @param combat  the combat model
 * @return {@code true} if combat concluded normally, {@code false} if quit
 */
public static boolean combatLoop(ApplicationContext context, Combat combat)
```

--------------------------------------------------------------------------------
Class: backpackhero.ui.FloorView (static utility methods in App context)
--------------------------------------------------------------------------------

*(Note: The FloorView record is documented above. Additional floor-related logic resides in `App`.)*

--------------------------------------------------------------------------------
Class: backpackhero.ui.App
--------------------------------------------------------------------------------

```java
/**
 * Application entry point and main game loop controller.
 * <p>
 * Manages floor progression, room event dispatching, and top-level input routing.
 */
public class App { }
```

-- Methods --

```java
/**
 * Application entry point.
 *
 * @param args command-line arguments (unused)
 */
public static void main(String[] args)
```

--------------------------------------------------------------------------------
Class: backpackhero.ui.InventoryView
--------------------------------------------------------------------------------

```java
/**
 * Full-screen inventory management overlay.
 * <p>
 * Allows the hero to reorganize items outside of combat.
 * Supports pickup, drop, rotation, trash, and floating items.
 * Can also display loot items (e.g., combat drops) that need placement.
 */
public final class InventoryView { }
```

-- Nested Records --

```java
/**
 * Fixed layout configuration for the inventory screen.
 *
 * @param screenWidth   screen width in pixels
 * @param screenHeight  screen height in pixels
 * @param titleY        y-coordinate for title text
 * @param backpackView  centered BackpackView instance
 */
private record Layout(int screenWidth, int screenHeight, int titleY, BackpackView backpackView) { }
```

-- Methods --

```java
/**
 * Opens the inventory screen and blocks until closed.
 * <p>
 * If {@code loot} is provided, it appears as a floating item that must
 * be placed before leaving. Used for combat drops and treasure pickups.
 *
 * @param context     Zen5 application context
 * @param hero        the hero whose backpack to display
 * @param loot        optional item to place as floating (null for normal inventory)
 * @param lootMessage optional message displayed when loot is present
 * @return Result indicating navigation intent (CONTINUE to close, QUIT to exit game)
 */
public static Result openInventory(ApplicationContext context, Hero hero,
                                    Equipment loot, String lootMessage)
```

--------------------------------------------------------------------------------
Class: backpackhero.ui.HealerView
--------------------------------------------------------------------------------

```java
/**
 * Healer room interaction screen.
 * <p>
 * Allows the hero to pay gold for HP restoration.
 */
public class HealerView { }
```

-- Constants --

```java
/** Gold cost per heal. */
private static final int HEAL_COST = 5;

/** HP restored per heal. */
private static final int HEAL_AMOUNT = 10;
```

-- Methods --

```java
/**
 * Runs the healer room interaction loop.
 *
 * @param context Zen5 application context
 * @param hero    the hero
 * @return Result indicating navigation intent
 */
public static Result healerLoop(ApplicationContext context, Hero hero)
```

--------------------------------------------------------------------------------
Class: backpackhero.ui.MerchantView
--------------------------------------------------------------------------------

```java
/**
 * Merchant shop interaction screen.
 * <p>
 * Displays purchasable items with shape previews and handles gold transactions.
 * Uses {@link LootTable#offerShop(int)} to generate inventory with dynamic pricing.
 * Each item displays its individual price based on quality and type.
 */
public class MerchantView { }
```

-- Constants --

```java
/** Background color for the merchant screen. */
private static final Color BG_COLOR;

/** Cell size for item shape preview rendering. */
private static final int PREVIEW_CELL_SIZE = 30;
```

-- Methods --

```java
/**
 * Runs the merchant shop interaction loop.
 * <p>
 * Generates shop inventory using {@link LootTable#offerShop(int)} which provides
 * items with individual prices. Displays up to 5 items with shape previews.
 * Uses shared {@link ItemManagementState} for item handling.
 *
 * @param context Zen5 application context
 * @param hero    the hero
 * @param room    the merchant room (inventory generated dynamically)
 * @return Result indicating navigation intent
 */
public static Result merchantLoop(ApplicationContext context, Hero hero, Room room)
```

--------------------------------------------------------------------------------
Class: backpackhero.ui.TreasureView
--------------------------------------------------------------------------------

```java
/**
 * Treasure room interaction screen.
 * <p>
 * Allows free item pickup with drag-and-drop placement in the backpack.
 */
public class TreasureView { }
```

-- Methods --

```java
/**
 * Runs the treasure room interaction loop.
 *
 * @param context Zen5 application context
 * @param hero    the hero
 * @param room    the treasure room containing loot
 * @return Result indicating navigation intent
 */
public static Result treasureLoop(ApplicationContext context, Hero hero, Room room)
```

--------------------------------------------------------------------------------
Class: backpackhero.ui.ViewUtils
--------------------------------------------------------------------------------

```java
/**
 * Shared utility methods for common UI operations.
 * <p>
 * Provides reusable functions for button drawing, coordinate validation,
 * item drop handling, held item management, and centered backpack view creation.
 * Eliminates code duplication across TreasureView, MerchantView, and InventoryView.
 */
public final class ViewUtils { }
```

-- Methods --

```java
/**
 * Validates whether a grid position is within backpack bounds.
 *
 * @param bp  backpack model
 * @param row row index
 * @param col column index
 * @return {@code true} if within [0, maxRows) × [0, maxCols)
 */
public static boolean isValidGridPos(Backpack bp, int row, int col)

/**
 * Attempts to place an item at screen coordinates.
 * <p>
 * If placement fails but coordinates are valid, adds to floating items.
 *
 * @param bpView        the backpack view
 * @param bp            backpack model
 * @param item          equipment to drop
 * @param x             screen x-coordinate
 * @param y             screen y-coordinate
 * @param floatingItems list to add displaced items
 * @return {@code true} if the item was handled (placed or floated)
 */
public static boolean tryDrop(BackpackView bpView, Backpack bp, Equipment item,
                               int x, int y, List<FloatingItem> floatingItems)

/**
 * Attempts to place floating items back into the backpack.
 *
 * @param bp    backpack model
 * @param items floating items to revalidate
 */
public static void revalidateFloatingItems(Backpack bp, List<FloatingItem> items)

/**
 * Draws a standard button with centered text.
 *
 * @param g    Graphics2D context
 * @param btn  button bounds
 * @param text label
 */
public static void drawButton(Graphics2D g, Rectangle2D.Float btn, String text)

/**
 * Returns the standard "Leave" button bounds (bottom-right corner).
 *
 * @param width  screen width
 * @param height screen height
 * @return Rectangle2D.Float for the leave button
 */
public static Rectangle2D.Float getLeaveButton(int width, int height)

/**
 * Returns the standard "Trash" button bounds (above leave button).
 *
 * @param width  screen width
 * @param height screen height
 * @return Rectangle2D.Float for the trash button
 */
public static Rectangle2D.Float getTrashButton(int width, int height)

/**
 * Draws text centered at the given coordinates.
 *
 * @param g    Graphics2D context
 * @param text string to draw
 * @param x    center x-coordinate
 * @param y    baseline y-coordinate
 */
public static void drawCenteredString(Graphics2D g, String text, int x, int y)

/**
 * Draws an item shape at arbitrary screen coordinates.
 *
 * @param g      Graphics2D context
 * @param bpView backpack view for cell sizing
 * @param item   equipment to draw
 * @param x      left x-coordinate
 * @param y      top y-coordinate
 * @param valid  whether to use normal or error coloring
 */
public static void drawItemShape(Graphics2D g, BackpackView bpView,
                                  Equipment item, int x, int y, boolean valid)

/**
 * Draws a floating item at its intended grid position.
 *
 * @param g      Graphics2D context
 * @param bpView backpack view
 * @param fi     floating item to draw
 */
public static void drawFloatingItem(Graphics2D g, BackpackView bpView, FloatingItem fi)

/**
 * Creates a BackpackView centered on screen with specified proportions.
 *
 * @param width        screen width
 * @param height       screen height
 * @param bp           backpack model
 * @param scale        fraction of screen size (e.g., 0.5 = 50%)
 * @param bottomMargin pixels above bottom edge
 * @return centered BackpackView
 */
public static BackpackView createCenteredBackpackView(int width, int height,
                                                       Backpack bp, double scale,
                                                       int bottomMargin)

/**
 * Draws a held item following the cursor with grid snapping.
 * <p>
 * When the pointer is inside the backpack area, the item snaps to grid cells
 * and is colored based on placement validity. Outside, it follows freely.
 *
 * @param g        Graphics2D context
 * @param bpView   backpack view for coordinate conversion
 * @param item     equipment being held
 * @param x        pointer x-coordinate
 * @param y        pointer y-coordinate
 * @param backpack backpack model for validity checking
 */
public static void drawHeldItem(Graphics2D g, BackpackView bpView, Equipment item,
                                 int x, int y, Backpack backpack)

/**
 * Attempts to pick up an item from the backpack at screen coordinates.
 * <p>
 * If an item is found, it is removed from the backpack and stored in the state.
 * The original position is recorded for potential cancellation.
 *
 * @param bpView   backpack view for coordinate conversion
 * @param backpack backpack model
 * @param x        screen x-coordinate
 * @param y        screen y-coordinate
 * @param state    item management state to update
 * @return the picked up Equipment, or null if nothing was picked up
 */
public static Equipment tryPickUpFromBackpack(BackpackView bpView, Backpack backpack,
                                               int x, int y, ItemManagementState state)

/**
 * Attempts to pick up a floating item at screen coordinates.
 * <p>
 * Searches through floating items and picks up the first one hit.
 *
 * @param bpView backpack view for coordinate conversion
 * @param state  item management state containing floating items
 * @param x      screen x-coordinate
 * @param y      screen y-coordinate
 * @return the picked up Equipment, or null if nothing was picked up
 */
public static Equipment tryPickUpFloating(BackpackView bpView, ItemManagementState state,
                                           int x, int y)

/**
 * Rotates the currently held item by 90° clockwise.
 * <p>
 * Only rotates if the item allows rotation (curses cannot be rotated).
 *
 * @param state item management state containing the held item
 */
public static void rotateHeldItem(ItemManagementState state)

/**
 * Trashes (permanently deletes) the currently held item.
 * <p>
 * Curses cannot be trashed and will remain held.
 *
 * @param state item management state containing the held item
 */
public static void trashHeldItem(ItemManagementState state)

/**
 * Draws a full-screen background with the specified color.
 *
 * @param g       Graphics2D context
 * @param bgColor background color
 * @param width   screen width
 * @param height  screen height
 */
public static void drawBackground(Graphics2D g, Color bgColor, int width, int height)

/**
 * Draws an item shape preview at fixed cell size.
 * <p>
 * Used for displaying item shapes in shop/treasure displays.
 *
 * @param g        Graphics2D context
 * @param eq       equipment to preview
 * @param x        left x-coordinate
 * @param y        top y-coordinate
 * @param cellSize pixel size per cell
 */
public static void drawItemPreview(Graphics2D g, Equipment eq, int x, int y, int cellSize)

/**
 * Draws an item shape preview with a black background.
 * <p>
 * Used for merchant shop item displays where contrast is needed.
 *
 * @param g        Graphics2D context
 * @param eq       equipment to preview
 * @param x        left x-coordinate
 * @param y        top y-coordinate
 * @param cellSize pixel size per cell
 */
public static void drawItemPreviewWithBackground(Graphics2D g, Equipment eq,
                                                   int x, int y, int cellSize)

/**
 * Cancels the held item operation.
 * <p>
 * If the item was from the backpack, attempts to return it to its original position
 * or converts it to a floating item. External items remain as floating items.
 *
 * @param backpack backpack model
 * @param state    item management state
 */
public static void cancelHeldItemToBackpack(Backpack backpack, ItemManagementState state)
```

================================================================================
END OF JAVADOC REFERENCE
================================================================================
