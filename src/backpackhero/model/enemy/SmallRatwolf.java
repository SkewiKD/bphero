package backpackhero.model.enemy;

public final class SmallRatwolf {
  private static final String NAME = "Small Ratwolf";
  private static final int MAX_HP = 12, ATK = 5, DEF_BLOCK = 6, XP = 5;
  private static final EnemyAction[] ACTIONS = { EnemyAction.ATTACK, EnemyAction.DEFEND };
  private static final int[] WEIGHTS = { 1, 1 }; // 50/50 phase 1

  private SmallRatwolf() {}
  public static Enemy spawn() {
    return new Enemy(NAME, MAX_HP, ATK, DEF_BLOCK, XP, ACTIONS, WEIGHTS);
  }
}