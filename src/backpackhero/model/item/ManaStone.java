package backpackhero.model.item;

import backpackhero.model.Combat;
import backpackhero.model.Hero;
import backpackhero.model.Shape;

/**
 * Passive item that increases the hero's maximum mana.
 * Not usable; detected by ApplyPassivesToHero.
 * Shape: 1×1 single cell.
 *
 * @param manaProvided mana capacity granted (must be positive)
 */
public record ManaStone(int manaProvided) implements Item {

    public ManaStone {
        if (manaProvided <= 0) {
            throw new IllegalArgumentException("Mana must be positive");
        }
    }

    @Override
    public boolean isUsable() {
        return false;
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
        return "Mana Stone";
    }

    @Override
    public String getShortStats() {
        return "+" + manaProvided + " mana";
    }

    @Override
    public boolean execute(Combat combat, Hero hero) {
        return false;
    }
}
