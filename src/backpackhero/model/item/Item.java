package backpackhero.model.item;

import backpackhero.model.Shape;

/**
 * Sealed interface for all backpack items.
 * Items are immutable data definitions (stats, shape).
 * Rotation/position state is managed by Equipment wrapper.
 */
public sealed interface Item permits Armor, Dart, Gold, MagicStuff, ManaStone, Shield, Sword, Curse {
    
    /**
     * Checks if item can be used during combat.
     * 
     * @return true if item has active combat effect, false if passive
     */
    boolean isUsable();
    
    /**
     * Gets the base shape pattern of this item.
     * 
     * @return Shape representing occupied cells (rotation 0°)
     */
    Shape getShape();
    
    /**
     * Gets energy cost to activate item.
     * 
     * @return energy cost, 0 if passive or uses other resource
     */
    int getEnergyCost();
    
    /**
     * Gets mana cost to activate item.
     * 
     * @return mana cost, 0 if doesn't use mana
     */
    int getManaCost();
    
    /**
     * Gets item's name for display.
     * 
     * @return item name
     */
    String getName();
}
