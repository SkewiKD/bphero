package backpackhero.model.item;

import java.util.Objects;

import backpackhero.model.Combat;
import backpackhero.model.Hero;
import backpackhero.model.Shape;
import backpackhero.model.StatusEffect;

/**
 * Potion that increases hero RAGE (damage boost).
 * Consumed on use.
 * Shape: 1x1.
 */
public record RagePotion(String name, int rageStacks, int duration, int sellPrice) implements Item {

    public RagePotion {
        Objects.requireNonNull(name, "name must not be null");
        if (rageStacks < 0)
            throw new IllegalArgumentException("Rage stacks cannot be negative");
        if (duration <= 0)
            throw new IllegalArgumentException("Duration must be positive");
        if (sellPrice < 0) {
            throw new IllegalArgumentException("Sell price cannot be negative");
        }
    }

    public RagePotion(String name, int rageStacks, int duration) {
        this(name, rageStacks, duration, rageStacks);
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
        // 1x1 shape
        return new Shape(1, 1, new boolean[][] { { true } });
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getShortStats() {
        return "+" + rageStacks + " Rage";
    }

    @Override
    public int getEnergyCost() {
        return 0;
    }

    @Override
    public boolean execute(Combat combat, Hero hero) {
        hero.addStatusEffect(StatusEffect.RAGE, rageStacks, duration);
        return true; // Item is consumed if execute returns true (depending on how Combat handles it)
    }

    @Override
    public boolean shouldConsumeAfterUse() {
        return true;
    }

    @Override
    public boolean canRotate() {
        return false;
    }

    @Override
    public boolean isWeapon() {
        return false;
    }
}
