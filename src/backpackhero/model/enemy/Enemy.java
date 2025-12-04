package backpackhero.model.enemy;

import backpackhero.model.Hero;
import backpackhero.model.Randoms;
import backpackhero.model.Shape;
import backpackhero.model.item.Curse;

import java.util.Map;
import java.util.Objects;

public final class Enemy {
  // --- fixed enemy type specification ---
  private final String name;
  private final int maxHp;
  private final int attackDamage;
  private final int defendBlock;
  private final int xpReward;

  // action pool & weights (e.g. {ATTACK=3, DEFEND=2, CURSE=1})
  private final Map<EnemyAction, Integer> actionWeights;

  // --- current state ---
  private int currentHp;
  private int protection;
  private EnemyAction plannedAction;

  public Enemy(String name, int maxHp, int attackDamage, int defendBlock, int xpReward,
      Map<EnemyAction, Integer> actionWeights) {

    Objects.requireNonNull(name, "name");
    Objects.requireNonNull(actionWeights, "actionWeights");
    if (maxHp <= 0)
      throw new IllegalArgumentException("maxHp <= 0");
    if (attackDamage < 0)
      throw new IllegalArgumentException("attackDamage < 0");
    if (defendBlock < 0)
      throw new IllegalArgumentException("defendBlock < 0");
    if (xpReward <= 0)
      throw new IllegalArgumentException("xpReward <= 0");

    if (actionWeights.isEmpty())
      throw new IllegalArgumentException("actionWeights empty");

    // weights >= 0
    actionWeights.forEach((action, weight) -> {
      Objects.requireNonNull(action, "action key is null");
      if (weight < 0)
        throw new IllegalArgumentException("weight for " + action + " < 0");
    });

    int totalWeight = actionWeights.values().stream()
        .mapToInt(Integer::intValue)
        .filter(w -> w > 0)
        .sum();
    if (totalWeight == 0)
      throw new IllegalArgumentException("all weights are zero");

    this.name = name;
    this.maxHp = maxHp;
    this.attackDamage = attackDamage;
    this.defendBlock = defendBlock;
    this.xpReward = xpReward;
    this.actionWeights = Map.copyOf(actionWeights);
    currentHp = maxHp;
    protection = 0;
  }

  // ---------- public api ----------
  public String getName() {
    return name;
  }

  public int maxHp() {
    return maxHp;
  }

  public int hp() {
    return currentHp;
  }

  public int protection() {
    return protection;
  }

  public int getAttackDamage() {
    return attackDamage;
  }

  public int getDefendBlock() {
    return defendBlock;
  }

  public int getXpReward() {
    return xpReward;
  }

  public boolean isAlive() {
    return currentHp > 0;
  }

  public EnemyAction getPlannedAction() {
    return plannedAction;
  }

  /** draws an action according to weights (seed via Randoms). */
  public void planNextAction() {
    // selects the next action based on weights
    int total = actionWeights.values().stream().mapToInt(Integer::intValue).sum();
    if (total <= 0)
      throw new IllegalStateException("sum(weights) <= 0");

    int r = Randoms.nextInt(total); // 0 <= r < total
    int acc = 0;
    for (var entry : actionWeights.entrySet()) {
      acc += entry.getValue();
      if (r < acc) {
        plannedAction = entry.getKey();
        return;
      }
    }
  }

  /** executes intent; CURSE/SPECIAL will be hooked later. */
  public Curse executeAction(Hero hero) {
    // performs the planned action
    Objects.requireNonNull(hero, "hero");
    if (plannedAction == null)
      throw new IllegalStateException("plannedAction is null (call planNextAction first)");

    // rule: non-persistent block (reset at start of enemy turn)
    resetProtection();

    Curse curse = null;
    switch (plannedAction) {
      case ATTACK -> hero.takeDamage(attackDamage);
      case DEFEND -> addProtection(defendBlock);
      case CURSE -> {
        curse = new Curse(new Shape(1, 2, new boolean[][] { { true }, { true } }));
      }
    }
    return curse;
  }

  public void takeDamage(int dmg) {
    // applies damage to the enemy
    if (dmg < 0)
      throw new IllegalArgumentException("dmg < 0");
    if (dmg == 0)
      return;
    int overflow = Math.max(0, dmg - protection);
    protection = Math.max(0, protection - dmg);
    currentHp = Math.max(0, currentHp - overflow);
  }

  public void resetProtection() {
    // resets protection to zero
    protection = 0;
  }

  public void addProtection(int amount) {
    // adds protection points
    if (amount < 0)
      throw new IllegalArgumentException("protection < 0");
    if (amount == 0)
      return;
    protection += amount;
  }

}
