package backpackhero.model.item;

import backpackhero.model.Shape;

/**
 * Armor increasing defence.
 */
public record Armor(String name, int defense) implements Item {

    public Armor {
        if (defense <= 0) {
            throw new IllegalArgumentException("Defense must be positive");
        }
    }

    @Override
    public boolean isUsable() {
        return false; // Passive
    }

    @Override
    public Shape getShape() {
        return new Shape(2, 2, new boolean[][] {
                { true, true },
                { true, false }
        });
    }

    @Override
    public int getEnergyCost() {
        return 0;
    }

    @Override
    public int getManaCost() {
        return 0;
    }

    @Override
    public String getName() {
        return name;
    }

    public int getDefense() {
        return defense;
    }
}
