package backpackhero.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import backpackhero.model.enemy.Enemy;
import backpackhero.model.enemy.EnemyAction;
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
  /** List of pending curses to resolve. */
  private final List<Curse> pendingCurses = new ArrayList<>();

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
    this.selectedTarget = enemies.get(0);

    hero.resetHeroTurn();
    hero.refillMana();

    for (var enemy : enemies) {
      enemy.startTurn();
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
    Objects.requireNonNull(target, "target is null");
    if (!enemies.contains(target)) {
      throw new IllegalArgumentException("Target is not in this combat");
    }
    if (!target.isAlive()) {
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
   * Awards XP if the enemy dies from this damage.
   *
   * @param dmg damage to deal (must be non-negative)
   */
  public void heroDealDamage(int dmg) {
    if (dmg < 0)
      throw new IllegalArgumentException("dmg < 0");

    autoSelectTarget();

    if (selectedTarget == null || !selectedTarget.isAlive())
      return;

    // Apply RAGE and WEAK modifiers
    var rage = hero.getStatusStacks(StatusEffect.RAGE);
    var weak = hero.getStatusStacks(StatusEffect.WEAK);
    var finalDamage = Math.max(0, dmg + rage - weak);

    if (finalDamage == 0)
      return;

    selectedTarget.takeDamage(finalDamage);
    if (!selectedTarget.isAlive()) {
      hero.addExperience(selectedTarget.getXpReward());
      autoSelectTarget();
    }
  }

  /**
   * Checks if there are pending curses to resolve.
   *
   * @return true if at least one curse is waiting
   */
  public boolean hasPendingCurse() {
    return !pendingCurses.isEmpty();
  }

  /**
   * Returns the number of pending curses.
   *
   * @return count of pending curses
   */
  public int pendingCurseCount() {
    return pendingCurses.size();
  }

  /**
   * Refuses the current pending curse (hero takes damage instead).
   *
   * @throws IllegalStateException if no pending curse
   */
  public void refusePendingCurse() {
    if (pendingCurses.isEmpty()) {
      throw new IllegalStateException("No pending curse to refuse");
    }
    pendingCurses.remove(0); // Remove the curse
    hero.refuseCurse(); // Apply damage
  }

  /**
   * Attempts to place the current pending curse at the specified position.
   * Also applies passives after successful placement.
   *
   * @param row target row in backpack
   * @param col target column in backpack
   * @return true if placement succeeded
   * @throws IllegalStateException if no pending curse
   */
  public boolean placePendingCurse(int row, int col) {
    if (pendingCurses.isEmpty()) {
      throw new IllegalStateException("No pending curse to place");
    }

    var curse = pendingCurses.get(0);
    var backpack = hero.backpack();

    if (backpack.insertCurse(curse, row, col)) {
      pendingCurses.remove(0); // Remove only if successfully placed
      backpack.applyPassivesTo(hero);
      return true;
    }
    return false;
  }

  /**
   * Ends the hero's turn and executes all enemies' planned actions.
   * Curses are queued for later resolution (not returned).
   */
  public void endHeroTurnAndPlayEnemy() {
    // 1. Hero turn-end effects
    hero.applyTurnEndEffects(); // POISON damage
    hero.decayStatusEffects(); // All effects -1

    // 2. Enemies act
    for (var enemy : enemies) {
      if (!enemy.isAlive())
        continue;

      enemy.startTurn();
      var action = enemy.act(hero); // POISON is applied here in Enemy.act()

      if (action == EnemyAction.CURSE) {
        pendingCurses.add(new Curse());
      }

      enemy.planNextAction();
      enemy.applyTurnEndEffects(); // Take poison damage
      enemy.decayStatusEffects();

      // Check for death from poison/turn-end effects
      if (!enemy.isAlive()) {
        hero.addExperience(enemy.getXpReward());
      }
    }

    // 3. Hero new turn
    hero.resetHeroTurn();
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
