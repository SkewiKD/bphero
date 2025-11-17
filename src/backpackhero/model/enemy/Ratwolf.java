package backpackhero.model.enemy;

public final class Ratwolf {
  private static final String NAME = "Ratwolf";
  private static final int MAX_HP = 20, ATK = 8, DEF_BLOCK = 8, XP = 12;
  private static final EnemyAction[] ACTIONS = {
    EnemyAction.ATTACK, EnemyAction.DEFEND, EnemyAction.CURSE
  };
  private static final int[] WEIGHTS = { 3, 2, 1 }; // pondération phase 2

  private Ratwolf() {}
  public static Enemy spawn() {
    return new Enemy(NAME, MAX_HP, ATK, DEF_BLOCK, XP, ACTIONS, WEIGHTS);
  }
}