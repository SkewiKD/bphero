package backpackhero.model.item;

import backpackhero.model.Combat;
import backpackhero.model.Hero;
import backpackhero.model.Shape;

/**
 * Passive item granting HP when adjacent weapons are used.
 * When a weapon occupying an adjacent cell is used, the hero heals 1 HP.
 * Shape: 1×1 single cell.
 */
public record HeartGem() implements Item {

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
    public int getManaCost() {
        return 0;
    }

    @Override
    public String getName() {
        return "Heart Gem";
    }

    @Override
    public String getShortStats() {
        return "+1 HP/adj";
    }

    @Override
    public boolean execute(Combat combat, Hero hero) {
        return false; // Passive, not directly usable
    }
}
