package backpackhero.model.enemy;

import java.util.Map;

/**
 * Ratwolf enemy.
 * Standard mid-tier enemy with balanced attack, defense, and curse
 * capabilities.
 * Stats: 20 HP, 8 ATK, 8 DEF, 12 XP.
 * Action weights: ATTACK=3, DEFEND=2, CURSE=1.
 */
public final class Ratwolf {
  private static final String NAME = "Ratwolf";
  private static final int MAX_HP = 20, ATK = 8, DEF_BLOCK = 8, XP = 12;
  private static final Map<EnemyAction, Integer> ACTION_WEIGHTS = Map.of(
      EnemyAction.ATTACK, 3,
      EnemyAction.DEFEND, 2,
      EnemyAction.CURSE, 1);

  /**
   * Creates a new Ratwolf enemy instance.
   *
   * @return freshly spawned Ratwolf
   */
  public static Enemy spawn() {
    return new Enemy(NAME, MAX_HP, ATK, DEF_BLOCK, XP, ACTION_WEIGHTS);
  }
}