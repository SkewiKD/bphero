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
    enemy.planNextAction(); // Initial telegraph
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
  public Curse endHeroTurnAndPlayEnemy() {
    if (!enemy.isAlive())
      return null; // ennemi mort : ne joue pas

    // 1. L'ennemi exécute l'action prévue
    var curse = enemy.executeAction(hero);

    // 2. Il prépare son intention pour le PROCHAIN tour
    enemy.planNextAction();

    // 3. Reset du héros (énergie, protection...)
    hero.resetHeroTurn();

    return curse;
  }

  public boolean finished() {
    return !hero.isAlive() || !enemy.isAlive();
  }
}
