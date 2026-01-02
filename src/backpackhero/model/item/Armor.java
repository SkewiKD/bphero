package backpackhero.model.item;

import backpackhero.model.Combat;
import backpackhero.model.Hero;
import backpackhero.model.Shape;

/**
 * Passive item providing ongoing defensive benefits.
 * Not directly usable (detected by ApplyPassivesToHero).
 * Affects other items (Hatchet damage penalty).
 * Shape: L-shaped (2×2 with one corner empty).
 *
 * @param name    display name
 * @param defense passive defense value (must be positive)
 */
public record Armor(String name, int defense, int sellPrice) implements Item {

    public Armor {
        if (defense <= 0) {
            throw new IllegalArgumentException("Defense must be positive");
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
    public String getName() {
        return name;
    }

    @Override
    public String getShortStats() {
        return "+" + defense + " def";
    }

    @Override
    public boolean execute(Combat combat, Hero hero) {
        return false;
    }

    /**
     * Returns the passive defense value.
     *
     * @return defense stat
     */
    public int getDefense() {
        return defense;
    }
}
