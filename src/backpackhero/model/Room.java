package backpackhero.model;

import backpackhero.model.enemy.Enemy;
import java.util.ArrayList;
import java.util.List;
import backpackhero.model.item.Equipment;

/**
 * a room in the dungeon.
 */
public class Room {
    private RoomType type;
    private List<Enemy> enemies;
    private boolean visited;
    private Position position;

    // doors: up, down, left, right
    private boolean[] doors;

    public Room(RoomType type, Position position) {
        // initializes a room with type and position
        this.type = type;
        this.position = position;
        enemies = new ArrayList<>();
        visited = false;
        doors = new boolean[4]; // default: all closed
    }

    public void setDoors(boolean up, boolean down, boolean left, boolean right) {
        // sets the state of all four doors
        doors[Direction.UP.ordinal()] = up;
        doors[Direction.DOWN.ordinal()] = down;
        doors[Direction.LEFT.ordinal()] = left;
        doors[Direction.RIGHT.ordinal()] = right;
    }

    public void setDoor(Direction dir, boolean open) {
        // sets the state of a specific door
        if (dir != null) {
            doors[dir.ordinal()] = open;
        }
    }

    public boolean hasDoor(Direction dir) {
        // checks if a specific door is open
        if (dir == null)
            return false;
        return doors[dir.ordinal()];
    }

    public void addEnemy(Enemy enemy) {
        enemies.add(enemy);
    }

    public RoomType getType() {
        return type;
    }

    public List<Enemy> getEnemies() {
        return new ArrayList<>(enemies);
    }

    public boolean isVisited() {
        return visited;
    }

    public void setVisited(boolean visited) {
        this.visited = visited;
    }

    public Position getPosition() {
        return position;
    }

    private List<Equipment> roomInventory = new ArrayList<>();
    private List<Integer> itemPrices = new ArrayList<>(); // prix (seulement pour le shop)

    public List<Equipment> getRoomInventory() {
        return roomInventory;
    }

    public void setRoomInventory(List<Equipment> inventory) {
        this.roomInventory = inventory;
        this.itemPrices = new ArrayList<>(); // reset prices for non-shop
    }

    public void setRoomInventory(List<Equipment> inventory, List<Integer> prices) {
        this.roomInventory = inventory;
        this.itemPrices = prices;
    }

    public List<Integer> getItemPrices() {
        return itemPrices;
    }

    public int getItemPrice(int index) {
        if (index >= 0 && index < itemPrices.size()) {
            return itemPrices.get(index);
        }
        return 0; // gratuit par défaut
    }
}
