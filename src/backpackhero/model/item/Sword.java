package backpackhero.model.item;

import backpackhero.model.Combat;
import java.util.Objects;

import backpackhero.model.Hero;
import backpackhero.model.Shape;

/**
 * Melee weapon dealing direct damage to enemies.
 * Shape: 1×3 vertical column.
 *
 * @param name       display name
 * @param damage     damage dealt per use (must be positive)
 * @param energyCost energy required (must be non-negative)
 */
public record Sword(String name, int damage, int energyCost, int sellPrice) implements Item {

    public Sword {
        Objects.requireNonNull(name, "name must not be null");
        if (damage <= 0) {
            throw new IllegalArgumentException("Damage must be positive: " + damage);
        }
        if (energyCost < 0) {
            throw new IllegalArgumentException("Energy cost cannot be negative");
        }
        if (sellPrice < 0) {
            throw new IllegalArgumentException("Sell price cannot be negative");
        }

    }

    public Sword(String name, int damage, int energyCost) {
        this(name, damage, energyCost, (int) (damage / 2));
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
        // returns the shape of the sword (1x3 vertical)
        return new Shape(1, 3, new boolean[][] {
                { true },
                { true },
                { true }
        });
    }

    @Override
    public int getEnergyCost() {
        return energyCost;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getShortStats() {
        return damage + " dmg, " + energyCost + " Energy";
    }

    @Override
    public boolean execute(Combat combat, Hero hero) {
        combat.heroDealDamage(damage);
        return true;
    }

    @Override
    public boolean isWeapon() {
        return true;
    }
}
