package backpackhero.model.enemy;

import java.util.Map;

/**
 * Small Ratwolf enemy.
 * Low-tier enemy that patrols the upper dungeon layers.
 * Stats based on wiki: 32 HP, 7-9 ATK, 14 DEF, 6 XP.
 * Adjusted for balance: 25 HP, 7 ATK, 10 DEF, 6 XP.
 * No curse ability.
 */
public final class SmallRatwolf {
  private static final String NAME = "Small Ratwolf";
  private static final int MAX_HP = 25, ATK = 7, DEF_BLOCK = 10, XP = 6;
  private static final Map<EnemyAction, Integer> ACTION_WEIGHTS = Map.of(
      EnemyAction.ATTACK, 3,
      EnemyAction.DEFEND, 2);

  /**
   * Creates a new Small Ratwolf enemy instance.
   *
   * @return freshly spawned Small Ratwolf
   */
  public static Enemy spawn() {
    return new Enemy(NAME, MAX_HP, ATK, DEF_BLOCK, XP, ACTION_WEIGHTS);
  }
}