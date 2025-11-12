package backpackhero.model;

/**
 * Immutable position in 2D grid.
 */
public record Position(int row, int col) {
    public Position {
        if (row < 0 || col < 0) {
            throw new IllegalArgumentException("Position coordinates must be non-negative");
        }
    }
}
