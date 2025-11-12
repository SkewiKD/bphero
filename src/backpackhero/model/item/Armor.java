package backpackhero.model.item;

import backpackhero.model.Shape;

/**
 * Armor increasing defence.
 */
public final class Armor implements Item {
    private final int defense;

    public Armor(int defense) {
        if (defense <= 0) {
            throw new IllegalArgumentException("Defense must be positive");
        }
        this.defense = defense;
    }

    @Override
    public boolean isUsable() { 
        return false; // Passive
    }
    
    @Override
    public Shape getShape() {
        return new Shape(2, 2, new boolean[][] {
            {true, true},
            {true, false}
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
        return "Armor";
    }
    
    public int getDefense() { 
        return defense; 
    }
}
