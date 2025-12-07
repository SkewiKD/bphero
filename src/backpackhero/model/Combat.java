package backpackhero.model;

import java.util.Objects;

import backpackhero.model.enemy.Enemy;
import backpackhero.model.item.Curse;

/**
 * Manages a single combat encounter between the hero and an enemy.
 * Handles turn sequencing, damage, XP awards on kills, and curse delivery.
 * Combat ends when either combatant's HP reaches zero.
 */
public final class Combat {
  /** The player character. */
  private final Hero hero;
  /** The enemy character. */
  private final Enemy enemy;

  /**
   * Initializes a combat encounter.
   * Resets hero turn state, refills mana, clears enemy protection, and
   * has the enemy plan its first action (telegraph).
   *
   * @param hero  the player (must not be null)
   * @param enemy the opponent (must not be null)
   */
  public Combat(Hero hero, Enemy enemy) {
    Objects.requireNonNull(hero, "hero is null");
    Objects.requireNonNull(enemy, "enemy is null");
    this.hero = hero;
    this.enemy = enemy;
    hero.resetHeroTurn();
    hero.refillMana();
    enemy.resetProtection();
    enemy.planNextAction(); // initial telegraph
  }

  /**
   * Returns the hero in this combat.
   *
   * @return the Hero instance
   */
  public Hero hero() {
    return hero;
  }

  /**
   * Returns the enemy in this combat.
   *
   * @return the Enemy instance
   */
  public Enemy enemy() {
    return enemy;
  }

  /**
   * Deals damage from the hero's side (via items or abilities).
   * Awards XP if the enemy dies from this damage. Does not consume resources.
   *
   * @param dmg damage to deal (must be non-negative)
   */
  public void heroDealDamage(int dmg) {
    // deals damage from hero to enemy
    if (dmg < 0)
      throw new IllegalArgumentException("dmg < 0");
    if (dmg == 0 || !enemy.isAlive())
      return;
    enemy.takeDamage(dmg);
    if (!enemy.isAlive()) {
      hero.addExperience(enemy.getXpReward());
    }
  }

  /**
   * Ends the hero's turn and executes the enemy's planned action.
   * After execution, the enemy plans its next action and the hero's turn resets.
   *
   * @return a Curse if the enemy's action was CURSE, otherwise null
   */
  public Curse endHeroTurnAndPlayEnemy() {
    // ends hero turn and executes enemy action
    if (!enemy.isAlive())
      return null; // enemy dead: does not play

    // 1. enemy executes planned action
    var curse = enemy.executeAction(hero);

    // 2. prepares intent for next turn
    enemy.planNextAction();

    // 3. hero reset (energy, protection...)
    hero.resetHeroTurn();

    return curse;
  }

  /**
   * Checks whether combat has concluded.
   *
   * @return {@code true} if either combatant is dead
   */
  public boolean finished() {
    return !hero.isAlive() || !enemy.isAlive();
  }
}
