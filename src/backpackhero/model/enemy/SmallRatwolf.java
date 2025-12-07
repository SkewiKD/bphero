package backpackhero.model.enemy;

import java.util.Map;

/**
 * Small Ratwolf enemy.
 * Standard low-tier enemy with basic attack and defense capabilities.
 * Stats: 12 HP, 5 ATK, 6 DEF, 5 XP.
 * Action weights: ATTACK=1, DEFEND=1.
 */
public final class SmallRatwolf {
  private static final String NAME = "Small Ratwolf";
  private static final int MAX_HP = 12, ATK = 5, DEF_BLOCK = 6, XP = 5;
  private static final Map<EnemyAction, Integer> ACTION_WEIGHTS = Map.of(
      EnemyAction.ATTACK, 1,
      EnemyAction.DEFEND, 1);

  /**
   * Creates a new Small Ratwolf enemy instance.
   *
   * @return freshly spawned Small Ratwolf
   */
  public static Enemy spawn() {
    return new Enemy(NAME, MAX_HP, ATK, DEF_BLOCK, XP, ACTION_WEIGHTS);
  }
}