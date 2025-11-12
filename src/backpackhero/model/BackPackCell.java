package backpackhero.model;
import backpackhero.model.item.Equipment;
/**
 * Represents a cell in the backpack grid.
 */
public class BackPackCell {
    private Equipment equipment;
    private boolean occupied;
    
    public BackPackCell() {
        this.equipment = null;
        this.occupied = false;
    }
    
    public boolean isOccupied() {
        return occupied;
    }
    
    public void setEquipment(Equipment equipment) {
        this.equipment = equipment;
        this.occupied = (equipment != null);
    }
    
    public Equipment getEquipment() {
        return equipment;
    }
    
    public void clear() {
        this.equipment = null;
        this.occupied = false;
    }
}
