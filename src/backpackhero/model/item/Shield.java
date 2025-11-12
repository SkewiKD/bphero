package backpackhero.model.item;

import backpackhero.model.Shape;

/**
 * Shield providing defense.
 */
public record Shield(int defense) implements Item {
    
    public Shield {
        if (defense <= 0) {
            throw new IllegalArgumentException("Defense must be positive");
        }
    }
    
    
    
    @Override
    public boolean isUsable() {
        return true;
    }
    
    @Override
    public Shape getShape() {
        return new Shape(2, 2, new boolean[][] {
            {true, true},
            {true, true}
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
        return "Wooden Shield";
    }
}
