package backpackhero.model.item;

import backpackhero.model.Combat;
import backpackhero.model.Hero;
import backpackhero.model.Shape;

/**
 * Consumable item that restores hero HP.
 * Shape: 1×1 single cell.
 * Energy Cost: 0.
 *
 * @param name       display name
 * @param healAmount HP restored (must be positive)
 */
public record HealthPotion(String name, int healAmount, int sellPrice) implements Item {

    public HealthPotion {
        if (healAmount <= 0) {
            throw new IllegalArgumentException("Heal amount must be positive: " + healAmount);
        }
        if (sellPrice < 0) {
            throw new IllegalArgumentException("Sell price cannot be negative");
        }
    }

    @Override
    public int getSellPrice() {
        return sellPrice;
    }

    @Override
    public boolean isUsable() {
        return true;
    }

    @Override
    public Shape getShape() {
        // returns the shape of the potion (1x1)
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
    public boolean shouldConsumeAfterUse() {
        return true;
    }

    @Override
    public String getShortStats() {
        return "+" + healAmount + " HP";
    }

    @Override
    public boolean execute(Combat combat, Hero hero) {
        hero.heal(healAmount);
        hero.removeStatusEffect(backpackhero.model.StatusEffect.POISON);
        return true;
    }

    /**
     * Returns the amount of HP restored.
     *
     * @return heal value
     */
    public int healAmount() {
        return healAmount;
    }
}
