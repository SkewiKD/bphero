package backpackhero.model.enemy;

import java.util.Map;

/**
 * Living Shadow enemy (ombre vivante).
 * Required Phase 3 enemy. Aggressive shadow doppelganger.
 * Wiki: 50 HP, 25 XP, occasionally passes turn, Curse: Big.
 * Adjusted: 40 HP, 10 ATK, 10 DEF, 20 XP.
 * Very aggressive, curses occasionally.
 */
public final class LivingShadow {
    private static final String NAME = "Living Shadow";
    private static final int MAX_HP = 40, ATK = 10, DEF_BLOCK = 10, XP = 20;
    private static final Map<EnemyAction, Integer> ACTION_WEIGHTS = Map.of(
            EnemyAction.ATTACK, 5,
            EnemyAction.DEFEND, 2,
            EnemyAction.CURSE, 2,
            EnemyAction.RAGE, 3);

    /**
     * Creates a new Living Shadow enemy instance.
     *
     * @return freshly spawned Living Shadow
     */
    public static Enemy spawn() {
        return new Enemy(NAME, MAX_HP, ATK, DEF_BLOCK, XP, ACTION_WEIGHTS);
    }
}
