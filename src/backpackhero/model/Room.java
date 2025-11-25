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
        doors[0] = up;
        doors[1] = down;
        doors[2] = left;
        doors[3] = right;
    }

    public boolean hasDoor(int direction) {
        if (direction < 0 || direction >= 4)
            return false;
        return doors[direction];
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
}
