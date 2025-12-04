package backpackhero.model;

import backpackhero.model.enemy.Enemy;
import java.util.ArrayList;
import java.util.List;

/**
 * A room in the dungeon.
 */
public class Room {
    private RoomType type;
    private List<Enemy> enemies;
    private boolean visited;
    private Position position;

    // Doors: up, down, left, right
    private boolean[] doors;

    public Room(RoomType type, Position position) {
        this.type = type;
        this.position = position;
        enemies = new ArrayList<>();
        visited = false;
        doors = new boolean[4]; // Default: all closed
    }

    public void setDoors(boolean up, boolean down, boolean left, boolean right) {
        doors[Direction.UP.ordinal()] = up;
        doors[Direction.DOWN.ordinal()] = down;
        doors[Direction.LEFT.ordinal()] = left;
        doors[Direction.RIGHT.ordinal()] = right;
    }

    public void setDoor(Direction dir, boolean open) {
        if (dir != null) {
            doors[dir.ordinal()] = open;
        }
    }

    public boolean hasDoor(Direction dir) {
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

    private List<backpackhero.model.item.Equipment> shopInventory = new ArrayList<>();

    public List<backpackhero.model.item.Equipment> getShopInventory() {
        return shopInventory;
    }

    public void setShopInventory(List<backpackhero.model.item.Equipment> inventory) {
        this.shopInventory = inventory;
    }
}
