package backpackhero.model.enemy;

import backpackhero.model.Hero;

/**
 * Base class for all enemies.
 */
public abstract class Enemy {
    protected int currentHp;
    protected int maxHp;
    protected int attackDamage;
    protected int protection;
    protected String name;
    protected int xpReward;
    protected EnemyAction plannedAction;
    
    public Enemy(String name, int maxHp, int attackDamage, int xpReward) {
        this.name = name;
        this.maxHp = maxHp;
        this.currentHp = maxHp;
        this.attackDamage = attackDamage;
        this.xpReward = xpReward;
        this.protection = 0;
    }
    
    public abstract void planNextAction();
    
    public void executeAction(Hero hero) {
        if (plannedAction == null) return;
        
        switch (plannedAction) {
            case ATTACK -> hero.takeDamage(attackDamage);
            case DEFEND -> protection += attackDamage;
        }
    }
    
    public void takeDamage(int damage) {
        int actualDamage = Math.max(0, damage - protection);
        currentHp = Math.max(0, currentHp - actualDamage);
        protection = Math.max(0, protection - damage);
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
    
    public String getName() {
        return name;
    }
    
    public int getXpReward() {
        return xpReward;
    }
    
    public EnemyAction getPlannedAction() {
        return plannedAction;
    }
}
