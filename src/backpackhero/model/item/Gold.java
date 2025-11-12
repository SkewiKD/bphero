package backpackhero.model.item;

import backpackhero.model.Shape;

/**
 * Player's gold.
 */
public final class Gold implements Item {
    private final int amount;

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
            {true}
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
        return "Gold";
    }

    public int getAmount() {
        return amount;
    }
}
