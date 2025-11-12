package backpackhero.model;

import backpackhero.model.item.Item;

public class Equipment {
    private final Item item;
    private final Shape shape;
    private int rotation;  // 0, 90, 180, 270
    private Position position;  // null si pas placé
    
    public void rotate() {
        rotation = (rotation + 90) % 360;
    }
    
    public List<Position> getOccupiedCells() {
        return shape.getRotatedPattern(rotation)
                    .stream()
                    .map(p -> p.translate(position))
                    .toList();
    }
}
