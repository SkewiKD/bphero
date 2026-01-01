package backpackhero.model.enemy;

import java.util.Map;

/**
 * Slime enemy (custom).
 * Low-tier enemy, slow but tanky. Defends more often.
 * Stats: 18 HP, 5 ATK, 8 DEF, 4 XP.
 * No curse ability.
 */
public final class Slime {
    private static final String NAME = "Slime";
    private static final int MAX_HP = 18, ATK = 5, DEF_BLOCK = 8, XP = 4;
    private static final Map<EnemyAction, Integer> ACTION_WEIGHTS = Map.of(
            EnemyAction.ATTACK, 2,
            EnemyAction.DEFEND, 3,
            EnemyAction.POISON, 10);

    /**
     * Creates a new Slime enemy instance.
     *
     * @return freshly spawned Slime
     */
    public static Enemy spawn() {
        return new Enemy(NAME, MAX_HP, ATK, DEF_BLOCK, XP, ACTION_WEIGHTS);
    }
}
