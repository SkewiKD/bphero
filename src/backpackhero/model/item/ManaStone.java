package backpackhero.model.item;

import backpackhero.model.Shape;

/**
 * Mana stone providing mana.
 */
public record ManaStone(int manaProvided) implements Item {
    
    public ManaStone {
        if (manaProvided <= 0) {
            throw new IllegalArgumentException("Mana must be positive");
        }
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
        return "Mana Stone";
    }
}
