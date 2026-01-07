package backpackhero.model;

import backpackhero.model.enemy.Enemy;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import backpackhero.model.item.Equipment;

/**
 * Represents a single room in a dungeon floor with type, position, and
 * connections.
 * Rooms may contain enemies, shop inventory, or treasure depending on type.
 * Door connections are stored per cardinal direction.
 */
public class Room {
    private RoomType type;
    private List<Enemy> enemies;
    private boolean visited;
    private Position position;
    private boolean[] doors;

    /**
     * Creates a room of the given type at the specified position.
     * All doors start closed.
     *
     * @param type     the room category
     * @param position grid location
     */
    public Room(RoomType type, Position position) {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(position, "position");
        this.type = type;
        this.position = position;
        enemies = new ArrayList<>();
        visited = false;
        doors = new boolean[4];
    }

    /**
     * Sets all four door states at once.
     *
     * @param up    UP door open
     * @param down  DOWN door open
     * @param left  LEFT door open
     * @param right RIGHT door open
     */
    public void setDoors(boolean up, boolean down, boolean left, boolean right) {
        doors[Direction.UP.ordinal()] = up;
        doors[Direction.DOWN.ordinal()] = down;
        doors[Direction.LEFT.ordinal()] = left;
        doors[Direction.RIGHT.ordinal()] = right;
    }

    /**
     * Sets a specific door's state.
     *
     * @param dir  direction
     * @param open whether the door is open
     */
    public void setDoor(Direction dir, boolean open) {
        if (dir != null) {
            doors[dir.ordinal()] = open;
        }
    }

    /**
     * Checks whether a door exists in the given direction.
     *
     * @param dir direction to check
     * @return {@code true} if the door is open
     */
    public boolean hasDoor(Direction dir) {
        if (dir == null)
            return false;
        return doors[dir.ordinal()];
    }

    /**
     * Adds an enemy to this room.
     *
     * @param enemy enemy to add
     */
    public void addEnemy(Enemy enemy) {
        Objects.requireNonNull(enemy, "enemy");
        enemies.add(enemy);
    }

    /**
     * Returns this room's type.
     *
     * @return the RoomType
     */
    public RoomType getType() {
        return type;
    }

    /**
     * Returns a copy of the enemy list.
     *
     * @return list of enemies
     */
    public List<Enemy> getEnemies() {
        return new ArrayList<>(enemies);
    }

    /**
     * Checks whether the hero has visited this room.
     *
     * @return {@code true} if visited
     */
    public boolean isVisited() {
        return visited;
    }

    /**
     * Marks the room as visited or not.
     *
     * @param visited new visited state
     */
    public void setVisited(boolean visited) {
        this.visited = visited;
    }

    /**
     * Returns this room's grid position.
     *
     * @return the Position
     */
    public Position getPosition() {
        return position;
    }

    private List<Equipment> roomInventory = new ArrayList<>();
    private List<Integer> itemPrices = new ArrayList<>(); // prix (seulement pour le shop)

    /**
     * Returns the shop/treasure inventory.
     *
     * @return unmodifiable list of available equipment
     */
    public List<Equipment> getRoomInventory() {
        return List.copyOf(roomInventory);
    }

    /**
     * Adds an item to the room's inventory.
     *
     * @param eq equipment to add
     */
    public void addInventoryItem(Equipment eq) {
        Objects.requireNonNull(eq, "equipment");
        roomInventory.add(eq);
    }

    /**
     * Sets the treasure inventory.
     *
     * @param inventory list of available equipment
     */
    public void setRoomInventory(List<Equipment> inventory) {
        Objects.requireNonNull(inventory, "inventory");
        roomInventory = inventory;
        itemPrices = new ArrayList<>(); // reset prices for non-shop
    }

    /**
     * Sets the shop inventory and prices.
     *
     * @param inventory list of available equipment
     * @param prices    list of item prices
     */
    public void setRoomInventory(List<Equipment> inventory, List<Integer> prices) {
        Objects.requireNonNull(inventory, "inventory");
        Objects.requireNonNull(prices, "prices");
        roomInventory = inventory;
        itemPrices = prices;
    }

    /**
     * Returns the shop inventory prices.
     *
     * @return list of item prices
     */
    public List<Integer> getItemPrices() {
        return itemPrices;
    }

    /**
     * Returns the price of the item at the given index.
     *
     * @param index item index
     * @return item price or 0 if index is out of bounds
     */
    public int getItemPrice(int index) {
        if (index >= 0 && index < itemPrices.size()) {
            return itemPrices.get(index);
        }
        return 0;
    }
}
