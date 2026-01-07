package backpackhero.model.item;

import backpackhero.model.Combat;
import backpackhero.model.Hero;
import backpackhero.model.Shape;

/**
 * Stackable currency item for purchases.
 * Multiple Gold items merge into a single stack in the backpack.
 * Shape: 1×1 single cell.
 */
public final class Gold implements Item {
    /** Stack size. */
    private final int amount;

    /**
     * Creates a gold stack.
     *
     * @param amount stack size (must be positive)
     */
    public Gold(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Gold amount must be positive");
        }
        this.amount = amount;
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
    public String getName() {
        return "Gold";
    }

    @Override
    public String getShortStats() {
        return amount + " gold";
    }

    @Override
    public boolean execute(Combat combat, Hero hero) {
        return false;
    }

    @Override
    public boolean canRotate() {
        return false;
    }

    /**
     * Returns the gold amount in this stack.
     *
     * @return gold count
     */
    public int getAmount() {
        return amount;
    }
}
