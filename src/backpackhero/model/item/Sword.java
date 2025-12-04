package backpackhero.model.item;

import backpackhero.model.Shape;

/**
 * Melee weapon (Épée en bois).
 * Deals damage to single enemy target.
 */

public record Sword(String name, int damage, int energyCost) implements Item {

    public Sword {
        if (damage <= 0) {
            throw new IllegalArgumentException("Damage must be positive: " + damage);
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
        // returns the shape of the sword (1x3 vertical)
        return new Shape(1, 3, new boolean[][] {
                { true },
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
        return name;
    }

    /**
     * Gets damage dealt by this sword.
     * 
     * @return base damage
     */
    public int damage() {
        // returns the damage value
        return damage;
    }
}
