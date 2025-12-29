package backpackhero.model.enemy;

import java.util.Map;

/**
 * Skeleton enemy (custom).
 * Mid-tier enemy with balanced attack and defense.
 * Stats: 22 HP, 7 ATK, 8 DEF, 8 XP.
 * Can curse the hero.
 */
public final class Skeleton {
    private static final String NAME = "Skeleton";
    private static final int MAX_HP = 22, ATK = 7, DEF_BLOCK = 8, XP = 8;
    private static final Map<EnemyAction, Integer> ACTION_WEIGHTS = Map.of(
            EnemyAction.ATTACK, 3,
            EnemyAction.DEFEND, 2,
            EnemyAction.CURSE, 1);

    /**
     * Creates a new Skeleton enemy instance.
     *
     * @return freshly spawned Skeleton
     */
    public static Enemy spawn() {
        return new Enemy(NAME, MAX_HP, ATK, DEF_BLOCK, XP, ACTION_WEIGHTS);
    }
}
