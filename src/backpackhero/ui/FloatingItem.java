package backpackhero.ui;

import backpackhero.model.item.Equipment;

/**
 * Shared record for floating items in UI views.
 */
public record FloatingItem(Equipment equipment, int row, int col) {

    /**
     * Checks if a click at (row, col) is on this floating item.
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
