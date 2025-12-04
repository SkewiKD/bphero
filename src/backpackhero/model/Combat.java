package backpackhero.model;

import java.util.Objects;

import backpackhero.model.enemy.Enemy;
import backpackhero.model.item.Curse;

public final class Combat {
  private final Hero hero;
  private final Enemy enemy;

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

  public Hero hero() {
    return hero;
  }

  public Enemy enemy() {
    return enemy;
  }

  /**
   * unique entry point to deal damage from hero side (items,
   * attacks...).
   * awards xp if the enemy dies. spends no resources.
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

  /** end of hero turn -> enemy plays intent, then new hero turn. */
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

  public boolean finished() {
    return !hero.isAlive() || !enemy.isAlive();
  }
}
