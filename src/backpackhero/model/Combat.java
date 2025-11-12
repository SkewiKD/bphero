package backpackhero.model;

import backpackhero.model.enemy.Enemy;
import java.util.ArrayList;
import java.util.List;

/**
 * Combat system managing turn-based battles.
 */
public class Combat {
    private Hero hero;
    private List<Enemy> enemies;
    private boolean isHeroTurn;
    private boolean combatEnded;
    
    public Combat(Hero hero, List<Enemy> enemies) {
        this.hero = hero;
        this.enemies = new ArrayList<>(enemies);
        this.isHeroTurn = true;
        this.combatEnded = false;
    }
    
    public void startCombat() {
        hero.resetEnergy();
        hero.resetProtection();
        for (Enemy enemy : enemies) {
            enemy.planNextAction();
        }
    }
    
    public void endHeroTurn() {
        if (combatEnded) return;
        
        isHeroTurn = false;
        executeEnemyTurns();
        
        removeDeadEnemies();
        checkCombatEnd();
        
        if (!combatEnded) {
            startNewHeroTurn();
        }
    }
    
    private void executeEnemyTurns() {
        for (Enemy enemy : enemies) {
            if (enemy.isAlive()) {
                enemy.executeAction(hero);
                enemy.planNextAction();
            }
        }
        hero.resetProtection();
    }
    
    private void startNewHeroTurn() {
        hero.resetEnergy();
        isHeroTurn = true;
    }
    
    private void removeDeadEnemies() {
        enemies.removeIf(e -> !e.isAlive());
    }
    
    private void checkCombatEnd() {
        if (enemies.isEmpty()) {
            combatEnded = true;
        } else if (!hero.isAlive()) {
            combatEnded = true;
        }
    }
    
    public boolean isCombatEnded() {
        return combatEnded;
    }
    
    public boolean isHeroTurn() {
        return isHeroTurn;
    }
    
    public List<Enemy> getEnemies() {
        return new ArrayList<>(enemies);
    }
    
    public boolean isVictory() {
        return combatEnded && enemies.isEmpty() && hero.isAlive();
    }
}
