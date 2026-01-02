package backpackhero.model.item;

import backpackhero.model.Combat;
import backpackhero.model.Hero;
import backpackhero.model.Shape;
import backpackhero.model.StatusEffect;

/**
 * Ranged weapon for quick strikes.
 * Shape: 1×2 vertical.
 *
 * @param damage     damage dealt (must be positive)
 * @param energyCost energy required (must be non-negative)
 * @param weakStacks weakness applied on hit (must be non-negative)
 */
public record Dart(int damage, int energyCost, int weakStacks, int duration, int sellPrice) implements Item {

    public Dart {
        if (damage < 0) {
            throw new IllegalArgumentException("Damage cannot be negative");
        }
        if (energyCost < 0) {
            throw new IllegalArgumentException("Energy cost cannot be negative");
        }
        if (weakStacks < 0) {
            throw new IllegalArgumentException("Weak stacks cannot be negative");
        }
        if (duration <= 0) {
            throw new IllegalArgumentException("Duration must be positive");
        }
        if (sellPrice < 0) {
            throw new IllegalArgumentException("Sell price cannot be negative");
        }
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
    public int getEnergyCost() {
        return energyCost;
    }

    @Override
    public String getName() {
        return "Dart";
    }

    @Override
    public String getShortStats() {
        return damage + " dmg, " + weakStacks + " weak, " + energyCost + " E";
    }

    @Override
    public boolean execute(Combat combat, Hero hero) {
        combat.heroDealDamage(damage);
        var target = combat.selectedTarget();
        if (target != null && target.isAlive() && weakStacks > 0) {
            target.addStatusEffect(StatusEffect.WEAK, weakStacks, duration);
        }
        return true;
    }

    @Override
    public boolean shouldConsumeAfterUse() {
        return true;
    }

    @Override
    public boolean isWeapon() {
        return true;
    }
}
