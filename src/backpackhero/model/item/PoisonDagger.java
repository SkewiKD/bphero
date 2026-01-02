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
public record PoisonDagger(int damage, int poisonStacks, int duration, int sellPrice) implements Item {

    public PoisonDagger {
        if (damage < 0)
            throw new IllegalArgumentException("Damage cannot be negative");
        if (poisonStacks < 0)
            throw new IllegalArgumentException("Poison stacks cannot be negative");
        if (duration <= 0)
            throw new IllegalArgumentException("Duration must be positive");
        if (sellPrice < 0)
            throw new IllegalArgumentException("Sell price cannot be negative");
    }

    @Override
    public int getSellPrice() {
        return sellPrice;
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
