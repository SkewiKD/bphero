package backpackhero.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import backpackhero.model.item.Curse;

public final class Hero {
  public static final int MAX_HP = 40;
  public static final int BASE_ENERGY = 3;

  private int hp = MAX_HP;
  private int protection = 0;
  private int energy = BASE_ENERGY;

  private int level = 1;
  private int experience = 0;
  private int gold = 0;
  private int mana = 0;
  private int maxMana = 0;
  private int curseRefusals = 0;
  private Backpack backpack;

  /** Malédictions en attente (reçues pendant le combat, à résoudre après). */
  private final List<Curse> pendingCurses = new ArrayList<>();

  public Hero() {
  }

  // --- Accesseurs essentiels ---
  public int hp() {
    return hp;
  }

  public int protection() {
    return protection;
  }

  public int energy() {
    return energy;
  }

  public boolean isAlive() {
    return hp > 0;
  }

  // --- Cycle de tour ---
  public void resetHeroTurn() {
    energy = BASE_ENERGY;
    protection = 0;
  }

  // --- Défense / Dégâts ---
  public void addProtection(int amount) {
    if (amount < 0)
      throw new IllegalArgumentException("protection < 0");
    if (amount == 0)
      return;
    protection += amount;
  }

  public void resetProtection() {
    protection = 0;
  }

  public void takeDamage(int dmg) {
    if (dmg < 0)
      throw new IllegalArgumentException("dmg < 0");
    if (dmg == 0)
      return;
    int overflow = Math.max(0, dmg - protection);
    protection = Math.max(0, protection - dmg);
    hp = Math.max(0, hp - overflow);
  }

  public void heal(int amount) {
    if (amount < 0)
      throw new IllegalArgumentException("heal < 0");
    if (amount == 0)
      return;
    hp = Math.min(MAX_HP, hp + amount);
  }

  // --- Énergie ---
  public boolean spendEnergy(int cost) {
    if (cost < 0)
      throw new IllegalArgumentException("energy cost < 0");
    if (energy < cost)
      return false;
    energy -= cost;
    return true;
  }

  public boolean useEnergy(int amount) {
    return spendEnergy(amount);
  }

  // --- Mana ---
  public boolean spendMana(int cost) {
    if (cost < 0)
      throw new IllegalArgumentException("mana cost < 0");
    if (mana < cost)
      return false;
    mana -= cost;
    return true;
  }

  public void gainMana(int amount) {
    if (amount < 0)
      throw new IllegalArgumentException("mana gain < 0");
    if (amount == 0)
      return;
    mana = Math.min(maxMana, mana + amount);
  }

  public void setMaxMana(int v) {
    if (v < 0)
      throw new IllegalArgumentException("maxMana < 0");
    maxMana = v;
    if (mana > maxMana)
      mana = maxMana;
  }

  public boolean useMana(int amount) {
    return spendMana(amount);
  }

  // --- Or ---
  public void addGold(int amount) {
    if (amount < 0)
      throw new IllegalArgumentException("gold gain < 0");
    if (amount == 0)
      return;
    gold += amount;
  }

  public boolean spendGold(int amount) {
    if (amount < 0)
      throw new IllegalArgumentException("gold cost < 0");
    if (gold < amount)
      return false;
    gold -= amount;
    return true;
  }

  // --- XP / Level-up ---
  public void addExperience(int xp) {
    if (xp < 0)
      throw new IllegalArgumentException("xp < 0");
    if (xp == 0)
      return;
    experience += xp;
    while (experience >= level * 10) {
      experience -= level * 10;
      level++;
      if (backpack != null) {
        backpack.expandBackpack(3);
      }
    }
  }

  // --- Curses ---
  public void resetCurseRefusals() {
    curseRefusals = 0;
  }

  public int incrementCurseRefusals() {
    return ++curseRefusals;
  }

  public void refuseCurse() {
    int dmg = incrementCurseRefusals();
    takeDamage(dmg);
  }

  // --- Gestion des malédictions en attente ---

  public void addPendingCurse(Curse curse) {
    Objects.requireNonNull(curse);
    pendingCurses.add(curse);
  }

  public List<Curse> getPendingCurses() {
    return List.copyOf(pendingCurses);
  }

  public void clearPendingCurses() {
    pendingCurses.clear();
  }

  // --- Getters utiles ---
  public int level() {
    return level;
  }

  public int experience() {
    return experience;
  }

  public int gold() {
    return gold;
  }

  public int mana() {
    return mana;
  }

  public int maxMana() {
    return maxMana;
  }

  public Backpack backpack() {
    return backpack;
  }

  public void setBackpack(Backpack bp) {
    backpack = Objects.requireNonNull(bp, "backpack");
  }
}
