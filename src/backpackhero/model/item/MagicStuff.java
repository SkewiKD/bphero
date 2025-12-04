package backpackhero.model.item;

import backpackhero.model.Shape;

/**
 * Magic weapon using mana.
 */
public record MagicStuff(int att, int attBonus, int def, int defBonus, int heal, int hpBonus) implements Item {
    public MagicStuff {
        if (att < 0)
            throw new IllegalArgumentException("att < 0");
        if (def < 0)
            throw new IllegalArgumentException("def < 0");
        if (heal < 0)
            throw new IllegalArgumentException("heal < 0");
    }

    @Override
    public boolean isUsable() {
        return true;
    }

    @Override
    public Shape getShape() {
        // returns the shape of the magic staff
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
        // returns the mana cost
        return 2;
    }

    @Override
    public String getName() {
        return "Magic Staff";
    }
}
