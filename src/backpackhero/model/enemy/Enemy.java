package backpackhero.model.enemy;

import backpackhero.model.Hero;
import backpackhero.model.Randoms;

import java.util.Map;
import java.util.Objects;

/**
 * Represents an enemy combatant with stats, action patterns, and state.
 * Enemies telegraph their next action, allowing tactical counterplay.
 * Action selection uses weighted randomness for varied behavior.
 */
public final class Enemy {
  /** Display name. */
  private final String name;
  /** Maximum health points. */
  private final int maxHp;
  /** Damage dealt on ATTACK action. */
  private final int attackDamage;
  /** Amount blocked by DEFEND action. */
  private final int defendBlock;
  /** Experience awarded on death. */
  private final int xpReward;

  /** Action selection weights (e.g., {ATTACK=3, DEFEND=2, CURSE=1}). */
  private final Map<EnemyAction, Integer> actionWeights;

  /** Current health points. */
  private int currentHp;
  /** Current protection points. */
  private int protection;
  /** The action the enemy will execute this turn. */
  private EnemyAction plannedAction;

  /**
   * Creates an enemy with the specified attributes.
   *
   * @param name          display name (must not be null)
   * @param maxHp         maximum HP (must be positive)
   * @param attackDamage  attack damage (must be non-negative)
   * @param defendBlock   block on defend (must be non-negative)
   * @param xpReward      XP on death (must be positive)
   * @param actionWeights action probabilities (must not be null or empty)
   */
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

    actionWeights.forEach((action, weight) -> {
      Objects.requireNonNull(action, "action key is null");
      if (weight < 0)
        throw new IllegalArgumentException("weight for " + action + " < 0");
    });

    var totalWeight = actionWeights.values().stream()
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

  /**
   * Returns the enemy's display name.
   *
   * @return name
   */
  public String getName() {
    return name;
  }

  /**
   * Returns maximum HP.
   *
   * @return max HP
   */
  public int maxHp() {
    return maxHp;
  }

  /**
   * Returns current HP.
   *
   * @return current HP
   */
  public int hp() {
    return currentHp;
  }

  /**
   * Returns current protection.
   *
   * @return block points
   */
  public int protection() {
    return protection;
  }

  /**
   * Returns attack damage value.
   *
   * @return damage on ATTACK
   */
  public int getAttackDamage() {
    return attackDamage;
  }

  /**
   * Returns defend block value.
   *
   * @return protection on DEFEND
   */
  public int getDefendBlock() {
    return defendBlock;
  }

  /**
   * Returns XP awarded on death.
   *
   * @return experience points
   */
  public int getXpReward() {
    return xpReward;
  }

  /**
   * Checks whether the enemy is alive.
   *
   * @return {@code true} if HP > 0
   */
  public boolean isAlive() {
    return currentHp > 0;
  }

  /**
   * Returns the telegraphed action for this turn.
   *
   * @return planned EnemyAction, or null if not yet planned
   */
  public EnemyAction getPlannedAction() {
    return plannedAction;
  }

  /**
   * Randomly selects the next action based on weights.
   * Uses deterministic iteration order (EnemyAction.values()) for consistency.
   */
  public void planNextAction() {
    // Sum only positive weights
    var total = actionWeights.values().stream()
        .filter(w -> w > 0)
        .mapToInt(Integer::intValue)
        .sum();
    if (total <= 0)
      throw new IllegalStateException("sum(weights) <= 0");

    var r = Randoms.nextInt(total);
    var acc = 0;
    // Iterate in deterministic order (enum declaration order)
    for (var action : EnemyAction.values()) {
      var weight = actionWeights.getOrDefault(action, 0);
      if (weight <= 0)
        continue; // Skip zero/negative weights
      acc += weight;
      if (r < acc) {
        plannedAction = action;
        return;
      }
    }
  }

  /**
   * Starts the enemy's turn by resetting temporary state.
   * Should be called at the beginning of each enemy turn.
   */
  public void startTurn() {
    resetProtection();
  }

  /**
   * Executes the planned action against the hero.
   * Returns the action that was executed.
   * Does NOT reset protection - call startTurn() first.
   *
   * @param hero the target (must not be null)
   * @return the EnemyAction that was executed
   */
  public EnemyAction act(Hero hero) {
    Objects.requireNonNull(hero, "hero");
    if (plannedAction == null)
      throw new IllegalStateException("plannedAction is null (call planNextAction first)");

    switch (plannedAction) {
      case ATTACK -> hero.takeDamage(attackDamage);
      case DEFEND -> addProtection(defendBlock);
      case CURSE -> {
      }
    }
    return plannedAction;
  }

  /**
   * Applies damage to the enemy, absorbed first by protection.
   *
   * @param dmg damage to apply (must be non-negative)
   */
  public void takeDamage(int dmg) {
    if (dmg < 0)
      throw new IllegalArgumentException("dmg < 0");
    if (dmg == 0)
      return;
    var overflow = Math.max(0, dmg - protection);
    protection = Math.max(0, protection - dmg);
    currentHp = Math.max(0, currentHp - overflow);
  }

  /**
   * Clears all protection points.
   */
  public void resetProtection() {
    protection = 0;
  }

  /**
   * Adds protection points.
   *
   * @param amount block to add (must be non-negative)
   */
  public void addProtection(int amount) {
    if (amount < 0)
      throw new IllegalArgumentException("protection < 0");
    if (amount == 0)
      return;
    protection += amount;
  }

}
