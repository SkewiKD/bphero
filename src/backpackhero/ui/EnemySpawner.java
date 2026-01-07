package backpackhero.ui;

import java.util.List;

import backpackhero.model.enemy.Enemy;
import backpackhero.model.enemy.EnemyPool;

public class EnemySpawner {
    /**
     * Spawns enemies for a floor using EnemyPool.
     * Delegates to the data-driven pool system.
     */
    public static List<Enemy> spawnEnemiesForFloor(int floorLevel) {
        int count = EnemyPool.getEnemyCount(floorLevel);
        return EnemyPool.spawnMultipleForFloor(floorLevel, count);
    }
}
