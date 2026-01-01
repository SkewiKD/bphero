package backpackhero.model.enemy;

import java.util.Map;

/**
 * Frog Wizard enemy (sorcier-grenouille).
 * Required Phase 3 enemy. Magic-focused with high curse rate.
 * Wiki: 45 HP, 8 XP, Poison + Curse abilities.
 * Adjusted: 35 HP, 6 ATK, 6 DEF, 12 XP.
 * Curses very frequently.
 */
public final class FrogSorcerer {
    private static final String NAME = "Frog Wizard";
    private static final int MAX_HP = 35, ATK = 6, DEF_BLOCK = 6, XP = 12;
    private static final Map<EnemyAction, Integer> ACTION_WEIGHTS = Map.of(
            EnemyAction.ATTACK, 2,
            EnemyAction.DEFEND, 1,
            EnemyAction.CURSE, 3,
            EnemyAction.POISON, 4);

    /**
     * Creates a new Frog Wizard enemy instance.
     *
     * @return freshly spawned Frog Wizard
     */
    public static Enemy spawn() {
        return new Enemy(NAME, MAX_HP, ATK, DEF_BLOCK, XP, ACTION_WEIGHTS);
    }
}
