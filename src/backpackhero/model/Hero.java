package backpackhero.model;

/**
 * The player's hero with health, stats and backpack.
 */
public class Hero {
    private static final int INITIAL_MAX_HP = 40;
    private static final int INITIAL_ENERGY = 3;
    
    private int currentHp;
    private int maxHp;
    private int level;
    private int experience;
    private int energy;
    private int mana;
    private int protection;
    private int gold;
    private Backpack backpack;
    
    public Hero() {
        this.maxHp = INITIAL_MAX_HP;
        this.currentHp = maxHp;
        this.level = 1;
        this.experience = 0;
        this.energy = INITIAL_ENERGY;
        this.mana = 0;
        this.protection = 0;
        this.gold = 0;
        this.backpack = new Backpack();
    }
    
    public void takeDamage(int damage) {
        int actualDamage = Math.max(0, damage - protection);
        currentHp = Math.max(0, currentHp - actualDamage);
        protection = Math.max(0, protection - damage);
    }
    
    public void heal(int amount) {
        currentHp = Math.min(maxHp, currentHp + amount);
    }
    
    public void addProtection(int amount) {
        protection += amount;
    }
    
    public void resetProtection() {
        protection = 0;
    }
    
    public void resetEnergy() {
        energy = INITIAL_ENERGY;
    }
    
    public void addExperience(int xp) {
        experience += xp;
        checkLevelUp();
    }
    
    private void checkLevelUp() {
        int xpNeeded = level * 10;
        if (experience >= xpNeeded) {
            level++;
            experience -= xpNeeded;
            backpack.expandBackpack(3);
        }
    }
    
    public boolean useEnergy(int amount) {
        if (energy >= amount) {
            energy -= amount;
            return true;
        }
        return false;
    }
    
    public boolean useMana(int amount) {
        if (mana >= amount) {
            mana -= amount;
            return true;
        }
        return false;
    }
    
    public void addGold(int amount) {
        gold += amount;
    }
    
    public boolean spendGold(int amount) {
        if (gold >= amount) {
            gold -= amount;
            return true;
        }
        return false;
    }
    
    public boolean isAlive() {
        return currentHp > 0;
    }
    
    public int getCurrentHp() {
        return currentHp;
    }
    
    public int getMaxHp() {
        return maxHp;
    }
    
    public int getLevel() {
        return level;
    }
    
    public int getExperience() {
        return experience;
    }
    
    public int getEnergy() {
        return energy;
    }
    
    public int getMana() {
        return mana;
    }
    
    public int getProtection() {
        return protection;
    }
    
    public int getGold() {
        return gold;
    }
    
    public Backpack getBackpack() {
        return backpack;
    }
}
