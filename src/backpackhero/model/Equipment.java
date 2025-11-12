package backpackhero.model;

import backpackhero.model.item.Item;
import java.util.Objects;

/**
 * Wrapper for items with position and rotation state.
 */
public class Equipment {
    private final Item item;
    private int rotation;
    private Position position;
    
    public Equipment(Item item) {
        this.item = Objects.requireNonNull(item, "Item cannot be null");
        this.rotation = 0;
        this.position = null;
    }
    
    public void rotate() {
        rotation = (rotation + 90) % 360;
    }
    
    public Shape getCurrentShape() {
        Shape base = item.getShape();
        int rotations = rotation / 90;
        
        for (int i = 0; i < rotations; i++) {
            base = base.rotate90();
        }
        return base;
    }
    
    public void setPosition(int row, int col) {
        this.position = new Position(row, col);
    }
    
    public Position getPosition() {
        return position;
    }
    
    public Item getItem() {
        return item;
    }
    
    public int getRotation() {
        return rotation;
    }
}
