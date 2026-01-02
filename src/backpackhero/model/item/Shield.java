package backpackhero.model.item;

import backpackhero.model.Combat;
import backpackhero.model.Hero;
import backpackhero.model.Shape;

/**
 * Defensive item providing protection (block).
 * <p>
 * Shape: 2×2 square.
 *
 * @param name       display name
 * @param defense    protection gained per use (must be positive)
 * @param energyCost energy required (must be non-negative)
 */
public record Shield(String name, int defense, int energyCost, int sellPrice) implements Item {

    public Shield {
        if (defense <= 0) {
            throw new IllegalArgumentException("Defense must be positive");
        }
        if (energyCost < 0) {
            throw new IllegalArgumentException("Energy cost cannot be negative");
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
        return new Shape(2, 2, new boolean[][] {
                { true, true },
                { true, true }
        });
    }

    @Override
    public int getEnergyCost() {
        return energyCost;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getShortStats() {
        return defense + " def, " + energyCost + " Energy";
    }

    @Override
    public boolean execute(Combat combat, Hero hero) {
        hero.addProtection(defense);
        return true;
    }
}
