package backpackhero.model.enemy;

import java.util.Map;

public final class SmallRatwolf {
  private static final String NAME = "Small Ratwolf";
  private static final int MAX_HP = 12, ATK = 5, DEF_BLOCK = 6, XP = 5;
  private static final Map<EnemyAction, Integer> ACTION_WEIGHTS = Map.of(
      EnemyAction.ATTACK, 1,
      EnemyAction.DEFEND, 1);

  private SmallRatwolf() {
  }

  public static Enemy spawn() {
    // creates a new instance of this enemy type
    return new Enemy(NAME, MAX_HP, ATK, DEF_BLOCK, XP, ACTION_WEIGHTS);
  }
}