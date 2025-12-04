package backpackhero.model.enemy;

import java.util.Map;

public final class Ratwolf {
  private static final String NAME = "Ratwolf";
  private static final int MAX_HP = 20, ATK = 8, DEF_BLOCK = 8, XP = 12;
  private static final Map<EnemyAction, Integer> ACTION_WEIGHTS = Map.of(
      EnemyAction.ATTACK, 3,
      EnemyAction.DEFEND, 2,
      EnemyAction.CURSE, 1);

  private Ratwolf() {
  }

  public static Enemy spawn() {
    // creates a new instance of this enemy type
    return new Enemy(NAME, MAX_HP, ATK, DEF_BLOCK, XP, ACTION_WEIGHTS);
  }
}