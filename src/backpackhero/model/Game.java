package backpackhero.model;

import backpackhero.model.enemy.Enemy;

/** Shim minimal pour Phase 2 : héros + sac + combat 1-ennemi. */
public final class Game {
    public enum State {
        IDLE, COMBAT
    }

    private final Hero hero;
    private final Backpack backpack;
    private Combat currentCombat;
    private State state = State.IDLE;

    public Game() {
        this.hero = new Hero();
        this.backpack = new Backpack();
        hero.setBackpack(backpack);
    }

    /** Démarre un combat 1-ennemi. */
    public void startCombat(Enemy enemy) {
        if (enemy == null || (currentCombat != null && !currentCombat.finished()))
            return;
        this.currentCombat = new Combat(hero, enemy);
        this.state = State.COMBAT;
    }

    /** Termine le combat en cours (si fini) et repasse à IDLE. */
    public void endCombat() {
        this.currentCombat = null;
        this.state = State.IDLE;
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

    public State state() {
        return state;
    }
}
