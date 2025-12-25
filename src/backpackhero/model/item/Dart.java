package backpackhero.model.item;

import backpackhero.model.Combat;
import backpackhero.model.Hero;
import backpackhero.model.Shape;

/**
 * Ranged weapon for quick strikes.
 * Shape: 1×2 vertical.
 * Energy Cost: 1.
 *
 * @param damage damage dealt (must be positive)
 */
public record Dart(int damage) implements Item {

    public Dart {
        if (damage <= 0) {
            throw new IllegalArgumentException("Damage must be positive");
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
        return 1;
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
    public boolean execute(Combat combat, Hero hero) {
        combat.heroDealDamage(damage);
        return true;
    }
}
