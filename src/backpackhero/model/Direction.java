package backpackhero.model;

/**
 * Enumerates the four cardinal directions for grid-based navigation.
 * Each constant carries row and column offset values used for movement
 * and adjacency calculations in both the dungeon floor and backpack grid.
 */
public enum Direction {
    /** Upward movement: row decreases by 1. */
    UP(-1, 0),
    /** Downward movement: row increases by 1. */
    DOWN(1, 0),
    /** Leftward movement: column decreases by 1. */
    LEFT(0, -1),
    /** Rightward movement: column increases by 1. */
    RIGHT(0, 1);

    /** Row offset for this direction (-1, 0, or 1). */
    private final int rowOffset;
    /** Column offset for this direction (-1, 0, or 1). */
    private final int colOffset;

    Direction(int rowOffset, int colOffset) {
        this.rowOffset = rowOffset;
        this.colOffset = colOffset;
    }

    /**
     * Returns the row offset for movement in this direction.
     *
     * @return -1 for UP, 1 for DOWN, 0 otherwise
     */
    public int rowOffset() {
        return rowOffset;
    }

    /**
     * Returns the column offset for movement in this direction.
     *
     * @return -1 for LEFT, 1 for RIGHT, 0 otherwise
     */
    public int colOffset() {
        return colOffset;
    }

    /**
     * Returns the opposite cardinal direction.
     *
     * @return the opposite direction
     */
    public Direction opposite() {
        return switch (this) {
            case UP -> DOWN;
            case DOWN -> UP;
            case LEFT -> RIGHT;
            case RIGHT -> LEFT;
        };
    }
}
