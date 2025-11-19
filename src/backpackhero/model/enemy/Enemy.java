package backpackhero.model.enemy;

import backpackhero.model.Hero;
import backpackhero.model.Randoms;
import backpackhero.model.Shape;
import backpackhero.model.item.Curse;

import java.util.Arrays;
import java.util.Objects;
import java.util.stream.IntStream;

public final class Enemy {
  // --- Spécification figée du type d'ennemi ---
  private final String name;
  private final int maxHp;
  private final int attackDamage;
  private final int defendBlock;
  private final int xpReward;

  // Pool d’actions & poids (ex: [ATTACK, DEFEND, CURSE], [3,2,1])
  private final EnemyAction[] actionPool;
  private final int[] weights;

  // --- État courant ---
  private int currentHp;
  private int protection;
  private EnemyAction plannedAction;

  public Enemy(String name, int maxHp, int attackDamage, int defendBlock, int xpReward,
      EnemyAction[] actionPool, int[] weights) {

    if (name == null || name.isBlank())
      throw new IllegalArgumentException("name");
    if (maxHp <= 0)
      throw new IllegalArgumentException("maxHp <= 0");
    if (attackDamage < 0)
      throw new IllegalArgumentException("attackDamage < 0");
    if (defendBlock < 0)
      throw new IllegalArgumentException("defendBlock < 0");
    if (xpReward <= 0)
      throw new IllegalArgumentException("xpReward <= 0");

    Objects.requireNonNull(actionPool, "actionPool");
    Objects.requireNonNull(weights, "weights");
    if (actionPool.length == 0)
      throw new IllegalArgumentException("actionPool empty");
    if (weights.length != actionPool.length)
      throw new IllegalArgumentException("weights length mismatch");

    // éléments non nulls + poids >= 0
    IntStream.range(0, actionPool.length).forEach(i -> {
      Objects.requireNonNull(actionPool[i], "actionPool[" + i + "]");
      if (weights[i] < 0)
        throw new IllegalArgumentException("weights[" + i + "] < 0");
    });

    int totalWeight = Arrays.stream(weights)
        .filter(w -> w > 0)
        .sum();
    if (totalWeight == 0)
      throw new IllegalArgumentException("all weights are zero");

    this.name = name;
    this.maxHp = maxHp;
    this.attackDamage = attackDamage;
    this.defendBlock = defendBlock;
    this.xpReward = xpReward;
    this.actionPool = actionPool.clone();
    this.weights = weights.clone();
    currentHp = maxHp;
    protection = 0;
  }

  // ---------- API publique ----------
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

  public int getXpReward() {
    return xpReward;
  }

  public boolean isAlive() {
    return currentHp > 0;
  }

  public EnemyAction getPlannedAction() {
    return plannedAction;
  }

  /** Tire une action selon les poids (seed via Randoms). */
  public void planNextAction() {
    int total = 0;
    for (int w : weights)
      total += w; // plus de clamp ici (poids négatifs interdits au ctor)
    if (total <= 0)
      throw new IllegalStateException("sum(weights) <= 0");

    int r = Randoms.nextInt(total); // 0 <= r < total
    int acc = 0;
    for (int i = 0; i < weights.length; i++) {
      acc += weights[i];
      if (r < acc) {
        plannedAction = actionPool[i];
        return;
      }
    }
  }

  /** Exécute l'intention; CURSE/SPECIAL seront branchés plus tard. */
  public void executeAction(Hero hero) {
    Objects.requireNonNull(hero, "hero");
    if (plannedAction == null)
      throw new IllegalStateException("plannedAction is null (call planNextAction first)");

    switch (plannedAction) {
      case ATTACK -> hero.takeDamage(attackDamage);
      case DEFEND -> addProtection(defendBlock);
      case CURSE -> {
        var curse = new Curse(0, 0, new Shape(1, 1, new boolean[][] { { true } }));
        var bp = hero.backpack();
        boolean placed = false;
        if (bp != null) {
          placed = bp.insertCurse(curse); // recouvre/jet, rotation interdite
          if (placed) {
            bp.applyPassivesTo(hero); // recalcul passifs
            hero.resetCurseRefusals(); // reset compteur refus
          }
        }
        if (!placed) {
          int k = hero.incrementCurseRefusals(); // refus/impossibilité k -> k dégâts
          hero.takeDamage(k);
        }
      }

      case SPECIAL -> {
        /* TODO Phase 2: effet spécial */ }
    }
    // Règle: block non persistant
    resetProtection();
  }

  public void takeDamage(int dmg) {
    if (dmg < 0)
      throw new IllegalArgumentException("dmg < 0");
    if (dmg == 0)
      return;
    int overflow = Math.max(0, dmg - protection);
    protection = Math.max(0, protection - dmg);
    currentHp = Math.max(0, currentHp - overflow);
  }

  public void resetProtection() {
    protection = 0;
  }

  public void addProtection(int amount) {
    if (amount < 0)
      throw new IllegalArgumentException("protection < 0");
    if (amount == 0)
      return;
    protection += amount;
  }

}
