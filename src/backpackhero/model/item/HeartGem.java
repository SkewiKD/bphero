package backpackhero.model.item;

import java.util.Objects;

import backpackhero.model.Combat;
import backpackhero.model.Hero;
import backpackhero.model.Shape;

/**
 * Passive item granting HP when adjacent weapons are used.
 * When a weapon occupying an adjacent cell is used, the hero heals 1 HP.
 * Shape: 1×1 single cell.
 */
public record HeartGem(String name, int sellPrice) implements Item {

    public HeartGem {
        Objects.requireNonNull(name);
        if (sellPrice < 0) {
            throw new IllegalArgumentException("Sell price cannot be negative");
        }
    }

    public HeartGem(String name) {
        this(name, 1);
    }

    @Override
    public boolean isUsable() {
        return false; // Passive item
    }

    @Override
    public Shape getShape() {
        return new Shape(1, 1, new boolean[][] {
                { true }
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
        return "+1 HP/adj";
    }

    @Override
    public boolean canRotate() {
        return false;
    }

    @Override
    public boolean execute(Combat combat, Hero hero) {
        return false;
    }
}
