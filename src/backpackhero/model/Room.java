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
    
    public Room(RoomType type, Position position) {
        this.type = type;
        this.position = position;
        this.enemies = new ArrayList<>();
        this.visited = false;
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
