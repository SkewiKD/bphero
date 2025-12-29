package backpackhero.model.enemy;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

import backpackhero.model.Randoms;

/**
 * Configures enemy spawn pools per floor.
 * Uses weighted spawners for flexible, extensible enemy spawning.
 * Adding new enemies = add to the pool, no code changes elsewhere.
 */
public final class EnemyPool {

    /** A weighted enemy spawner entry with validation. */
    private record SpawnEntry(Supplier<Enemy> spawner, int weight) {
        private SpawnEntry {
            Objects.requireNonNull(spawner, "spawner is null");
            if (weight <= 0) {
                throw new IllegalArgumentException("weight must be positive");
            }
        }
    }

    /** Pools for each floor (index 0 = floor 1, etc.). */
    private static final List<List<SpawnEntry>> FLOOR_POOLS = createPools();

    /**
     * Creates and initializes all floor pools.
     */
    private static List<List<SpawnEntry>> createPools() {
        var pools = new ArrayList<List<SpawnEntry>>();

        // Floor 1: Easy enemies (no curse)
        var floor1 = new ArrayList<SpawnEntry>();
        floor1.add(new SpawnEntry(SmallRatwolf::spawn, 2));
        floor1.add(new SpawnEntry(Slime::spawn, 2));
        addPool(pools, floor1);

        // Floor 2: Medium enemies (can curse)
        var floor2 = new ArrayList<SpawnEntry>();
        floor2.add(new SpawnEntry(Ratwolf::spawn, 3));
        floor2.add(new SpawnEntry(Skeleton::spawn, 2));
        floor2.add(new SpawnEntry(FrogSorcerer::spawn, 2));
        addPool(pools, floor2);

        // Floor 3+: Hard enemies
        var floor3 = new ArrayList<SpawnEntry>();
        floor3.add(new SpawnEntry(LivingShadow::spawn, 3));
        floor3.add(new SpawnEntry(BeeQueen::spawn, 1)); // Boss, rarer
        addPool(pools, floor3);

        return pools;
    }

    /** Adds a pool after validating it's not empty. */
    private static void addPool(List<List<SpawnEntry>> pools, List<SpawnEntry> pool) {
        if (pool.isEmpty()) {
            throw new IllegalArgumentException("pool cannot be empty");
        }
        pools.add(pool);
    }

    private EnemyPool() {
    }

    /**
     * Spawns a random enemy appropriate for the given floor.
     * Uses weighted probabilities from the floor's pool.
     *
     * @param floorLevel floor number (1-indexed)
     * @return a randomly spawned enemy
     */
    public static Enemy spawnForFloor(int floorLevel) {
        int index = Math.min(floorLevel - 1, FLOOR_POOLS.size() - 1);
        index = Math.max(0, index);

        var pool = FLOOR_POOLS.get(index);
        int chosen = pickWeighted(pool);
        return pool.get(chosen).spawner().get();
    }

    /**
     * Picks an index from the pool using weighted probabilities.
     */
    private static int pickWeighted(List<SpawnEntry> pool) {
        int total = 0;
        for (var entry : pool) {
            total += entry.weight();
        }

        int r = Randoms.nextInt(total);
        int acc = 0;
        for (int i = 0; i < pool.size(); i++) {
            acc += pool.get(i).weight();
            if (r < acc) {
                return i;
            }
        }
        throw new IllegalStateException("no enemy selected");
    }

    /**
     * Spawns multiple enemies for a floor.
     *
     * @param floorLevel floor number
     * @param count      number of enemies to spawn
     * @return list of spawned enemies
     */
    public static List<Enemy> spawnMultipleForFloor(int floorLevel, int count) {
        var enemies = new ArrayList<Enemy>();
        for (int i = 0; i < count; i++) {
            enemies.add(spawnForFloor(floorLevel));
        }
        return enemies;
    }

    /**
     * Returns enemy count for a floor.
     * Floor 1: 1, Floor 2: 1-2, Floor 3+: 2-3
     */
    public static int getEnemyCount(int floorLevel) {
        if (floorLevel == 1) {
            return 1;
        } else if (floorLevel == 2) {
            return 1 + Randoms.nextInt(2);
        } else {
            return 2 + Randoms.nextInt(2);
        }
    }
}
