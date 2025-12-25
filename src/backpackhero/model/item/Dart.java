package backpackhero.model.item;

import backpackhero.model.Combat;
import backpackhero.model.Hero;
import backpackhero.model.Shape;

/**
 * Ranged weapon for quick strikes.
 * Shape: 1×2 vertical.
 *
 * @param damage     damage dealt (must be positive)
 * @param energyCost energy required (must be non-negative)
 */
public record Dart(int damage, int energyCost) implements Item {

    public Dart {
        if (damage <= 0) {
            throw new IllegalArgumentException("Damage must be positive");
        }
        if (energyCost < 0) {
            throw new IllegalArgumentException("Energy cost cannot be negative");
        }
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
    public int getManaCost() {
        return 0;
    }

    @Override
    public String getName() {
        return "Dart";
    }

    @Override
    public String getShortStats() {
        return damage + " dmg, " + energyCost + " Energy";
    }

    @Override
    public boolean execute(Combat combat, Hero hero) {
        combat.heroDealDamage(damage);
        return true;
    }
}
