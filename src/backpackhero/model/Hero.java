package backpackhero.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.HashMap;
import java.util.Map;

/**
 * Represents the player character with all combat stats, resources, and
 * progression.
 * The hero is the central entity in gameplay: they take damage, gain
 * protection,
 * spend energy and mana to use items, accumulate experience to level up,
 * and manage gold for purchases.
 */
public final class Hero {
  /** Maximum hit points the hero can have. */
  public static final int MAX_HP = 40;
  /** Base energy the hero has at the start of each turn. */
  public static final int BASE_ENERGY = 3;

  private int hp = MAX_HP;
  /** Current protection the hero has. */
  private int protection = 0;
  /** Base protection the hero has (permanent). */
  private int baseProtection = 0;
  private int energy = BASE_ENERGY;

  private int level = 1;
  private int experience = 0;
  private int mana = 0;
  private int maxMana = 0;
  private int curseRefusals = 0;
  private Backpack backpack;

  /** Active status effects instances. */
  private List<StatusInstance> statusEffects = new ArrayList<>();

  /**
   * Returns current hit points.
   *
   * @return HP remaining (0 to MAX_HP)
   */
  public int hp() {
    return hp;
  }

  /**
   * Returns current protection (damage shield).
   *
   * @return temporary block points
   */
  public int protection() {
    return protection;
  }

  /**
   * Returns remaining energy for the current turn.
   *
   * @return available action points
   */
  public int energy() {
    return energy;
  }

  /**
   * Checks whether the hero is still alive.
   *
   * @return {@code true} if HP > 0
   */
  public boolean isAlive() {
    return hp > 0;
  }

  /**
   * Resets hero stats for a new combat turn.
   * Energy is restored to BASE_ENERGY; protection is reset to baseProtection.
   */
  public void resetHeroTurn() {
    energy = BASE_ENERGY;
    protection = baseProtection;
  }

  private void checkPositive(int amount, String name) {
    if (amount < 0)
      throw new IllegalArgumentException(name + " < 0");
  }

  /**
   * Adds temporary protection points.
   *
   * @param amount block to add (must be non-negative)
   */
  public void addProtection(int amount) {
    checkPositive(amount, "protection");
    if (amount == 0)
      return;
    protection += amount;
  }

  /**
   * Sets the permanent base protection from armor.
   *
   * @param amount base protection to set (must be non-negative)
   */
  public void setBaseProtection(int amount) {
    checkPositive(amount, "baseProtection");
    baseProtection = amount;
  }

  /**
   * Applies incoming damage, absorbed first by protection then HP.
   * Damage exceeding protection overflows into HP.
   *
   * @param dmg damage to apply (must be non-negative)
   */
  public void takeDamage(int dmg) {
    checkPositive(dmg, "dmg");
    if (dmg == 0)
      return;
    var overflow = Math.max(0, dmg - protection);
    protection = Math.max(0, protection - dmg);
    hp = Math.max(0, hp - overflow);
  }

  /**
   * Restores hero health.
   *
   * @param amount health to restore (must be non-negative)
   */
  public void heal(int amount) {
    checkPositive(amount, "heal");
    if (amount == 0)
      return;
    hp = Math.min(MAX_HP, hp + amount);
  }

  /**
   * Consumes energy if sufficient.
   *
   * @param cost energy cost (must be non-negative)
   * @return {@code true} if energy was sufficient, {@code false} otherwise
   */
  public boolean spendEnergy(int cost) {
    checkPositive(cost, "energy cost");
    if (energy < cost)
      return false;
    energy -= cost;
    return true;
  }

  /**
   * Consumes mana if sufficient.
   *
   * @param cost mana cost (must be non-negative)
   * @return {@code true} if mana was sufficient, {@code false} otherwise
   */
  public boolean spendMana(int cost) {
    checkPositive(cost, "mana cost");
    if (mana < cost)
      return false;
    mana -= cost;
    return true;
  }

  /**
   * Sets the maximum mana and refills if necessary.
   *
   * @param v maximum mana to set (must be non-negative)
   */
  public void setMaxMana(int v) {
    checkPositive(v, "maxMana");
    maxMana = v;
    if (mana > maxMana)
      mana = maxMana;
  }

  /**
   * Refills mana to maximum.
   */
  public void refillMana() {
    mana = maxMana;
  }

  private int expansionPoints = 0;

  /**
   * Returns the number of expansion points available.
   *
   * @return expansion points
   */
  public int getExpansionPoints() {
    return expansionPoints;
  }

  /**
   * Spends an expansion point if available.
   *
   * @return {@code true} if an expansion point was spent, {@code false} otherwise
   */
  public boolean spendExpansionPoint() {
    if (expansionPoints > 0) {
      expansionPoints--;
      return true;
    }
    return false;
  }

  /**
   * Adds experience and handles level up.
   *
   * @param xp experience to add (must be non-negative)
   */
  public void addExperience(int xp) {
    checkPositive(xp, "xp");
    if (xp == 0)
      return;
    experience += xp;
    while (experience >= level * 10) {
      experience -= level * 10;
      level++;
      expansionPoints += 3 + Randoms.nextInt(2);
    }
  }

  /**
   * Increments the number of curse refusals.
   *
   * @return new number of curse refusals
   */
  public int incrementCurseRefusals() {
    return ++curseRefusals;
  }

  /**
   * Refuses a curse, dealing damage based on the number of refusals.
   */
  public void refuseCurse() {
    var dmg = incrementCurseRefusals();
    takeDamage(dmg);
  }

  /**
   * Returns the current level.
   *
   * @return level
   */
  public int level() {
    return level;
  }

  /**
   * Returns the current experience.
   *
   * @return experience
   */
  public int experience() {
    return experience;
  }

  /**
   * Returns the current mana.
   *
   * @return mana
   */
  public int mana() {
    return mana;
  }

  /**
   * Returns the maximum mana.
   *
   * @return maximum mana
   */
  public int maxMana() {
    return maxMana;
  }

  /**
   * Returns the current backpack.
   *
   * @return backpack
   */
  public Backpack backpack() {
    return backpack;
  }

  /**
   * Sets the backpack.
   *
   * @param bp backpack to set (must not be null)
   */
  public void setBackpack(Backpack bp) {
    Objects.requireNonNull(bp, "backpack");
    backpack = bp;
  }

  /**
   * Adds a status effect instance.
   *
   * @param effect   the status effect to add
   * @param power    the intensity of the effect
   * @param duration number of turns the effect lasts
   */
  public void addStatusEffect(StatusEffect effect, int power, int duration) {
    Objects.requireNonNull(effect, "effect");
    if (power <= 0 || duration <= 0)
      return;

    statusEffects.add(new StatusInstance(effect, power, duration));
  }

  /**
   * Returns the number of stacks of a status effect.
   *
   * @param effect the status effect to check
   * @return number of stacks (0 if not present)
   */
  public int getStatusStacks(StatusEffect effect) {
    Objects.requireNonNull(effect, "effect");
    return statusEffects.stream()
        .filter(i -> i.effect() == effect)
        .mapToInt(StatusInstance::power)
        .sum();
  }

  /**
   * Returns all active status effects.
   *
   * @return map of effects to stack counts
   */
  public Map<StatusEffect, Integer> getActiveEffects() {
    var map = new HashMap<StatusEffect, Integer>();
    for (var instance : statusEffects) {
      map.merge(instance.effect(), instance.power(), Integer::sum);
    }
    return map;
  }

  /**
   * Returns all status effect instances.
   * 
   * @return unmodifiable list of status instances
   */
  public List<StatusInstance> getStatusEffects() {
    return List.copyOf(statusEffects);
  }

  /**
   * Applies turn-end effects (POISON damage).
   * Poison damage ignores block and directly damages HP.
   */
  public void applyTurnEndEffects() {
    var totalPoison = getStatusStacks(StatusEffect.POISON);
    if (totalPoison > 0) {
      hp = Math.max(0, hp - totalPoison); // Direct HP damage, ignores protection
    }
  }

  /**
   * Decays all status effects by decreasing their duration by 1.
   * Removes effects that have expired (duration <= 0).
   */
  public void decayStatusEffects() {
    var nextEffects = new ArrayList<StatusInstance>();
    for (var instance : statusEffects) {
      var decayed = instance.decay();
      if (decayed.duration() > 0) {
        nextEffects.add(decayed);
      }
    }
    statusEffects = nextEffects;
  }

  /**
   * Removes all instances of a specific status effect.
   *
   * @param effect the status effect to remove
   */
  public void removeStatusEffect(StatusEffect effect) {
    Objects.requireNonNull(effect, "effect");
    statusEffects.removeIf(i -> i.effect() == effect);
  }

  /**
   * Clears all active status effects.
   */
  public void clearStatusEffects() {
    statusEffects.clear();
  }

  /**
   * Checks whether the hero has a key in their backpack.
   *
   * @return {@code true} if a key is present
   */
  public boolean hasKey() {
    for (var eq : backpack.getEquipments()) {
      if (eq.item().isKey())
        return true;
    }
    return false;
  }

  /**
   * Removes and consumes a key from the backpack.
   */
  public void consumeKey() {
    for (var eq : backpack.getEquipments()) {
      if (eq.item().isKey()) {
        backpack.removeEquipment(eq);
        return;
      }
    }
  }

  /**
   * Calculates the total sell value of all equipment in the backpack.
   *
   * @return sum of getSellPrice() for all items
   */
  public int getEquipmentValue() {
    var total = 0;
    for (var eq : backpack.getEquipments()) {
      total += eq.item().getSellPrice();
    }
    return total;
  }

  /**
   * Counts the number of curses in the backpack.
   *
   * @return number of curse items
   */
  public int getCurseCount() {
    var count = 0;
    for (var eq : backpack.getEquipments()) {
      if (eq.item().isCurse()) {
        count++;
      }
    }
    return count;
  }

  /**
   * Calculates the final score based on hero stats and progression.
   * Formula: hp*5 + equipmentValue*20 + floorReached*50 + gold*2 - curses*100
   * Score cannot be negative.
   *
   * @param floorReached the highest floor reached
   * @return the calculated score (minimum 0)
   */
  public int calculateScore(int floorReached) {
    var hpScore = hp * 5;
    var equipScore = getEquipmentValue() * 20;
    var floorScore = floorReached * 50;
    var goldScore = backpack.getGoldAmount() * 2;
    var cursePenalty = getCurseCount() * 100;
    return Math.max(0, hpScore + equipScore + floorScore + goldScore - cursePenalty);
  }
}
