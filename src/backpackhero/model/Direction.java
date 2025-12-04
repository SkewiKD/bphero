package backpackhero.model;

/**
 * Represents the four cardinal directions in the grid.
 */
public enum Direction {
    UP(-1, 0),
    DOWN(1, 0),
    LEFT(0, -1),
    RIGHT(0, 1);

    private final int rowOffset;
    private final int colOffset;

    Direction(int rowOffset, int colOffset) {
        this.rowOffset = rowOffset;
        this.colOffset = colOffset;
    }

    public int rowOffset() {
        // returns the row offset
        return rowOffset;
    }

    public int colOffset() {
        // returns the column offset
        return colOffset;
    }

    public Direction opposite() {
        // returns the opposite direction
        return switch (this) {
            case UP -> DOWN;
            case DOWN -> UP;
            case LEFT -> RIGHT;
            case RIGHT -> LEFT;
        };
    }
}
