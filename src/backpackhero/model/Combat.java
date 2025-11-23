package backpackhero.model;

import java.util.Objects;

import backpackhero.model.enemy.Enemy;

public final class Combat {
  private final Hero hero;
  private final Enemy enemy;

  public Combat(Hero hero, Enemy enemy) {
    Objects.requireNonNull(hero, "hero is null");
    Objects.requireNonNull(enemy, "enemy is null");
    this.hero = hero;
    this.enemy = enemy;
    hero.resetHeroTurn();
    enemy.resetProtection();
  }

  public Hero hero() {
    return hero;
  }

  public Enemy enemy() {
    return enemy;
  }

  /**
   * Point d'entrée UNIQUE pour infliger des dégâts côté héros (items,
   * attaques...).
   * Attribue l'XP si l'ennemi meurt. Ne dépense aucune ressource.
   */
  public void heroDealDamage(int dmg) {
    if (dmg < 0)
      throw new IllegalArgumentException("dmg < 0");
    if (dmg == 0 || !enemy.isAlive())
      return;
    enemy.takeDamage(dmg);
    if (!enemy.isAlive()) {
      hero.addExperience(enemy.getXpReward());
    }
  }

  /** Fin de tour héros → l'ennemi joue son intention, puis nouveau tour héros. */
  public void endHeroTurnAndPlayEnemy() {
    if (!enemy.isAlive())
      return; // ennemi mort : ne joue pas
    enemy.planNextAction(); // tirage via RNG centrale
    enemy.executeAction(hero); // applique (et reset sa protection)
    hero.resetHeroTurn(); // nouveau tour héros (énergie=3, protection=0)
  }

  public boolean finished() {
    return !hero.isAlive() || !enemy.isAlive();
  }
}
