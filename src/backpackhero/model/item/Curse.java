package backpackhero.model.item;

import backpackhero.model.Shape;

/**
 * Curse given by enemies that takes backpack space and decreases player's
 * statistics.
 */
public record Curse(Shape curseShape) implements Item {

    @Override
    public boolean isUsable() {
        return false;
    }

    @Override
    public Shape getShape() {
        return curseShape;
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

    @Override
    public boolean canRotate() {
        return false;
    }
}
