package backpackhero.ui.inventory;

import java.util.Objects;
import backpackhero.model.item.Equipment;

/**
 * Represents an item temporarily displaced from the backpack grid.
 * Used when items are picked up or cannot be immediately placed back.
 * Stores both the equipment and its intended grid position.
 *
 * @param equipment the held equipment
 * @param row       intended row position
 * @param col       intended column position
 */
public record FloatingItem(Equipment equipment, int row, int col) {
    public FloatingItem {
        Objects.requireNonNull(equipment, "equipment");
    }

    /**
     * Checks if a click at grid coordinates hits this floating item.
     *
     * @param clickRow clicked row
     * @param clickCol clicked column
     * @return {@code true} if the click overlaps any occupied cell
     */
    public boolean containsClick(int clickRow, int clickCol) {
        var shape = equipment.getCurrentShape();
        for (var pos : shape.getOccupiedPositions()) {
            if (row + pos.row() == clickRow && col + pos.col() == clickCol) {
                return true;
            }
        }
        return false;
    }
}
