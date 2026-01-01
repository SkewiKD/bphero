package backpackhero.model.item;

import backpackhero.model.Combat;
import backpackhero.model.Hero;
import backpackhero.model.Shape;
import backpackhero.model.StatusEffect;

/**
 * Poison Dagger weapon.
 * Deals damage and applies poison stacks to the target enemy.
 * Shape: 1x2 (vertical dagger).
 */
public record PoisonDagger(int damage, int poisonStacks, int duration) implements Item {

    /**
     * Creates a poison dagger with specified stats.
     *
     * @param damage       base damage dealt
     * @param poisonStacks poison stacks applied on hit
     * @param duration     duration of the poison effect in turns
     */
    public PoisonDagger {
        if (damage < 0)
            throw new IllegalArgumentException("Damage cannot be negative");
        if (poisonStacks < 0)
            throw new IllegalArgumentException("Poison stacks cannot be negative");
        if (duration <= 0)
            throw new IllegalArgumentException("Duration must be positive");
    }

    @Override
    public boolean isUsable() {
        return true;
    }

    @Override
    public Shape getShape() {
        return new Shape(1, 2, new boolean[][] {
                { true },
                { true }
        });
    }

    @Override
    public String getName() {
        return "Poison Dagger";
    }

    @Override
    public String getShortStats() {
        return damage + "D, " + poisonStacks + "Poison," + duration + "T";
    }

    @Override
    public int getManaCost() {
        return 0;
    }

    @Override
    public int getEnergyCost() {
        return 2;
    }

    @Override
    public boolean execute(Combat combat, Hero hero) {
        // Deal damage
        combat.heroDealDamage(damage);

        // Apply poison to the selected enemy
        var target = combat.selectedTarget();
        if (target != null && target.isAlive()) {
            target.addStatusEffect(StatusEffect.POISON, poisonStacks, duration);
        }

        return true;
    }

    @Override
    public boolean isWeapon() {
        return true;
    }
}
