package backpackhero.model.enemy;

import java.util.Map;

/**
 * Queen Bee enemy (reine des abeilles).
 * Required Phase 3 enemy. Boss of floor 3.
 * Wiki: 74 HP, 20 XP, 15 ATK, Summon: Lil Bee, Poison.
 * Adjusted: 60 HP, 14 ATK, 14 DEF, 25 XP.
 * Balanced attack/defense, can curse.
 */
public final class BeeQueen {
    private static final String NAME = "Queen Bee";
    private static final int MAX_HP = 60, ATK = 14, DEF_BLOCK = 14, XP = 25;
    private static final Map<EnemyAction, Integer> ACTION_WEIGHTS = Map.of(
            EnemyAction.ATTACK, 4,
            EnemyAction.DEFEND, 3,
            EnemyAction.CURSE, 2,
            EnemyAction.POISON, 3,
            EnemyAction.WEAK, 2);

    /**
     * Creates a new Queen Bee enemy instance.
     *
     * @return freshly spawned Queen Bee
     */
    public static Enemy spawn() {
        return new Enemy(NAME, MAX_HP, ATK, DEF_BLOCK, XP, ACTION_WEIGHTS);
    }
}
