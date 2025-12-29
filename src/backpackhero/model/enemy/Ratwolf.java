package backpackhero.model.enemy;

import java.util.Map;

/**
 * Ratwolf enemy.
 * Mid-tier enemy that patrols the dungeon halls.
 * Stats based on wiki: 45 HP, 7-9 ATK, 13-16 DEF, 6 XP.
 * Adjusted for balance: 35 HP, 8 ATK, 12 DEF, 8 XP.
 * Can curse the hero.
 */
public final class Ratwolf {
  private static final String NAME = "Ratwolf";
  private static final int MAX_HP = 35, ATK = 8, DEF_BLOCK = 12, XP = 8;
  private static final Map<EnemyAction, Integer> ACTION_WEIGHTS = Map.of(
      EnemyAction.ATTACK, 4,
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