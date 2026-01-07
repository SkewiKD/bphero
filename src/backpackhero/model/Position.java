package backpackhero.model;

import java.util.Objects;

/**
 * 2D grid coordinate representing a position in the dungeon or
 * backpack.
 *
 * @param row the row index (0-indexed, increases downward)
 * @param col the column index (0-indexed, increases rightward)
 */
public record Position(int row, int col) {

    /**
     * Returns a new position offset by the given direction.
     *
     * @param dir the direction to move toward
     * @return a new Position shifted by the direction's row and column offsets
     */
    public Position moved(Direction dir) {
        Objects.requireNonNull(dir, "dir");
        return new Position(row + dir.rowOffset(), col + dir.colOffset());
    }
}
