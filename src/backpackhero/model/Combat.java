package backpackhero.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import backpackhero.model.enemy.Enemy;
import backpackhero.model.item.Curse;

/**
 * Manages a combat encounter between the hero and one or more enemies.
 * Handles turn sequencing, damage, XP awards on kills, and curse delivery.
 * Combat ends when the hero dies or all enemies are defeated.
 */
public final class Combat {
  /** The player character. */
  private final Hero hero;
  /** The list of enemies in this combat. */
  private final List<Enemy> enemies;
  /** The currently selected target for attacks. */
  private Enemy selectedTarget;

  /**
   * Initializes a combat encounter with multiple enemies.
   * Resets hero turn state, refills mana, initializes all enemies.
   *
   * @param hero    the player (must not be null)
   * @param enemies the opponents (must not be null or empty)
   */
  public Combat(Hero hero, List<Enemy> enemies) {
    Objects.requireNonNull(hero, "hero is null");
    Objects.requireNonNull(enemies, "enemies is null");
    if (enemies.isEmpty()) {
      throw new IllegalArgumentException("enemies list cannot be empty");
    }

    this.hero = hero;
    this.enemies = new ArrayList<>(enemies);
    this.selectedTarget = enemies.get(0); // Default to first enemy

    hero.resetHeroTurn();
    hero.refillMana();

    for (var enemy : enemies) {
      enemy.resetProtection();
      enemy.planNextAction();
    }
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
   * Returns all enemies in this combat.
   *
   * @return unmodifiable list of enemies
   */
  public List<Enemy> enemies() {
    return List.copyOf(enemies);
  }

  /**
   * Returns only the living enemies.
   *
   * @return list of alive enemies
   */
  public List<Enemy> aliveEnemies() {
    return enemies.stream().filter(Enemy::isAlive).toList();
  }

  /**
   * Returns the currently selected target for attacks.
   *
   * @return the selected Enemy, or null if none selected
   */
  public Enemy selectedTarget() {
    return selectedTarget;
  }

  /**
   * Sets the target for the next attack.
   *
   * @param target the enemy to target (must be in the combat and alive)
   */
  public void setSelectedTarget(Enemy target) {
    if (target != null && !enemies.contains(target)) {
      throw new IllegalArgumentException("Target is not in this combat");
    }
    if (target != null && !target.isAlive()) {
      throw new IllegalArgumentException("Cannot target a dead enemy");
    }
    this.selectedTarget = target;
  }

  /**
   * Automatically selects the first alive enemy as target if current target is
   * dead.
   */
  public void autoSelectTarget() {
    if (selectedTarget == null || !selectedTarget.isAlive()) {
      var alive = aliveEnemies();
      selectedTarget = alive.isEmpty() ? null : alive.get(0);
    }
  }

  /**
   * Deals damage from the hero's side to the selected target.
   * Awards XP if the enemy dies from this damage. Does not consume resources.
   *
   * @param dmg damage to deal (must be non-negative)
   */
  public void heroDealDamage(int dmg) {
    if (dmg < 0)
      throw new IllegalArgumentException("dmg < 0");

    autoSelectTarget();

    if (dmg == 0 || selectedTarget == null || !selectedTarget.isAlive())
      return;

    selectedTarget.takeDamage(dmg);
    if (!selectedTarget.isAlive()) {
      hero.addExperience(selectedTarget.getXpReward());
      autoSelectTarget(); // Switch to next alive enemy
    }
  }

  /**
   * Ends the hero's turn and executes all enemies' planned actions.
   * After execution, each enemy plans its next action and the hero's turn resets.
   *
   * @return a Curse if any enemy's action was CURSE, otherwise null
   */
  public Curse endHeroTurnAndPlayEnemy() {
    Curse curse = null;

    for (var enemy : enemies) {
      if (!enemy.isAlive())
        continue;

      var enemyCurse = enemy.executeAction(hero);
      if (enemyCurse != null) {
        curse = enemyCurse; // Return last curse (could accumulate if needed)
      }
      enemy.planNextAction();
    }

    hero.resetHeroTurn();
    return curse;
  }

  /**
   * Checks whether combat has concluded.
   *
   * @return {@code true} if hero is dead OR all enemies are dead
   */
  public boolean finished() {
    return !hero.isAlive() || aliveEnemies().isEmpty();
  }

  /**
   * Returns the number of alive enemies.
   *
   * @return count of living enemies
   */
  public int aliveEnemyCount() {
    return enemies.stream()
        .mapToInt(e -> e.isAlive() ? 1 : 0)
        .sum();
  }
}
