package backpackhero.model;

import backpackhero.model.enemy.Enemy;

/** Shim minimal pour Phase 2 : héros + sac + combat 1-ennemi. */
public final class Game {
    private final Hero hero;
    private final Backpack backpack;
    private Combat currentCombat;

    public Game() {
        hero = new Hero();
        backpack = new Backpack();
        hero.setBackpack(backpack);
    }

    /** Démarre un combat 1-ennemi. */
    public void startCombat(Enemy enemy) {
        if (enemy == null || (currentCombat != null && !currentCombat.finished()))
            return;
        currentCombat = new Combat(hero, enemy);
    }

    /** Termine le combat en cours (si fini) et repasse à EXPLORATION. */
    public void endCombat() {
        currentCombat = null;
    }

    public boolean isGameOver() {
        return !hero.isAlive();
    }

    // Getters simples
    public Hero hero() {
        return hero;
    }

    public Backpack backpack() {
        return backpack;
    }

    public Combat currentCombat() {
        return currentCombat;
    }

    public GameState state() {
        return (currentCombat != null) ? GameState.COMBAT : GameState.EXPLORATION;
    }
}
