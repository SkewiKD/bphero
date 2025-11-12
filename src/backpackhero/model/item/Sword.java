package backpackhero.model.item;

import backpackhero.model.Shape;

/**
 * Melee weapon (Épée en bois).
 * Deals damage to single enemy target.
 */


public record Sword(int damage) implements Item {
    
    public Sword {
        if (damage <= 0) {
            throw new IllegalArgumentException("Damage must be positive: " + damage);
        }
    }
    
    
    
    @Override
    public boolean isUsable() {
        return true;
    }
    
    @Override
    public Shape getShape() {
        // Sword is 1×3 (vertical)
        return new Shape(1, 3, new boolean[][] {
            {true},
            {true},
            {true}
        });
    }
    
    @Override
    public int getEnergyCost() {
        return 1;
    }
    
    @Override
    public int getManaCost() {
        return 0;
    }
    
    @Override
    public String getName() {
        return "Wooden Sword";
    }
    
    /**
     * Gets damage dealt by this sword.
     * 
     * @return base damage
     */
    public int damage() {
        return damage;
    }
}
