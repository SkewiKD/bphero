package backpackhero.model;

/**
 * Immutable position in 2D grid.
 */
public record Position(int row, int col) {
    public Position {

    }

    public Position moved(Direction dir) {
        // returns a new position moved in the given direction
        return new Position(row + dir.rowOffset(), col + dir.colOffset());
    }
}
