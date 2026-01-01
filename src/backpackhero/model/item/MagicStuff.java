package backpackhero.model.item;

import backpackhero.model.Combat;
import backpackhero.model.Hero;
import backpackhero.model.Shape;

/**
 * Magical weapon consuming mana instead of energy.
 * Shape: L-shaped (2×2 with one corner empty).
 *
 * @param att      attack damage
 * @param manaCost mana required to use
 */
public record MagicStuff(int att, int manaCost) implements Item {
    public MagicStuff {
        if (att < 0)
            throw new IllegalArgumentException("att < 0");
        if (manaCost < 0)
            throw new IllegalArgumentException("manaCost < 0");
    }

    @Override
    public boolean isUsable() {
        return true;
    }

    @Override
    public Shape getShape() {
        return new Shape(2, 2, new boolean[][] {
                { true, false },
                { true, true }
        });
    }

    @Override
    public int getEnergyCost() {
        return 0;
    }

    @Override
    public int getManaCost() {
        return manaCost;
    }

    @Override
    public String getName() {
        return "Magic Staff";
    }

    @Override
    public String getShortStats() {
        return att + " dmg, " + manaCost + " Mana";
    }

    @Override
    public boolean execute(Combat combat, Hero hero) {
        combat.heroDealDamage(att);
        return true;
    }

    @Override
    public boolean isWeapon() {
        return true;
    }
}
