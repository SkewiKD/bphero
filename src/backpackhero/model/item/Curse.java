package backpackhero.model.item;

import backpackhero.model.Shape;

/**
 * Debuff item forced into the backpack by enemy curse actions.
 * Occupies space and cannot be rotated.
 * Shape: 1×2 vertical.
 */
public record Curse() implements Item {

    @Override
    public boolean isUsable() {
        return false;
    }

    @Override
    public Shape getShape() {
        return new Shape(1, 2, new boolean[][] { { true }, { true } });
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
        return "Curse";
    }

    /**
     * Curses cannot be rotated.
     *
     * @return {@code false} always
     */
    @Override
    public boolean canRotate() {
        return false;
    }
}
