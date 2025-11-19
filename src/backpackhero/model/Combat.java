package backpackhero.model;

import java.util.Objects;

import backpackhero.model.enemy.Enemy;

public final class Combat {
  private final Hero hero;
  private final Enemy enemy;

  public Combat(Hero hero, Enemy enemy) {
    this.hero = Objects.requireNonNull(hero, "hero is null");
    this.enemy = Objects.requireNonNull(enemy, "enemy is null");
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
    int d = Math.max(0, dmg);
    if (d == 0 || !enemy.isAlive())
      return;
    enemy.takeDamage(d);
    if (!enemy.isAlive()) {
      hero.addExperience(enemy.getXpReward());
    }
  }

  /**
   * Attaque basique pour tests console : coûte 1 énergie puis inflige les dégâts.
   */
  public void heroAttack(int dmg) {
    if (!hero.spendEnergy(1))
      return;
    heroDealDamage(Math.max(0, dmg));
  }

  /**
   * Défense basique pour tests console : coûte 1 énergie puis ajoute du block.
   */
  public void heroDefend(int block) {
    if (!hero.spendEnergy(1))
      return;
    hero.addProtection(Math.max(0, block));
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
