package backpackhero.model.item;

import backpackhero.model.Combat;
import backpackhero.model.Hero;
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
    public String getName() {
        return "Curse";
    }

    @Override
    public boolean execute(Combat combat, Hero hero) {
        return false;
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

    @Override
    public boolean isCurse() {
        return true;
    }
}
