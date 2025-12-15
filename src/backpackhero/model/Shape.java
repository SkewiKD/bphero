package backpackhero.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Defines a geometric pattern for item placement in the backpack.
 * Shapes are represented as boolean matrices indicating occupied cells.
 * Supports 90° clockwise rotation for inventory management flexibility.
 *
 * @param width   number of columns in the pattern (must be positive)
 * @param height  number of rows in the pattern (must be positive)
 * @param pattern 2D boolean array where {@code true} marks occupied cells
 */
public record Shape(int width, int height, boolean[][] pattern) {

  public Shape {
    Objects.requireNonNull(pattern, "pattern");
    if (width <= 0 || height <= 0)
      throw new IllegalArgumentException("Dimensions must be positive");
  }

  /**
   * Returns a new Shape rotated 90° clockwise.
   *
   * @return rotated Shape
   */
  public Shape rotated() {
    boolean[][] rotatedPattern = new boolean[width][height];
    for (int i = 0; i < height; i++) {
      for (int j = 0; j < width; j++) {
        rotatedPattern[j][height - 1 - i] = pattern[i][j];
      }
    }
    return new Shape(height, width, rotatedPattern);
  }

  /**
   * Computes the list of relative cell positions occupied by this shape.
   *
   * @return unmodifiable list of Position objects for each {@code true} cell
   */
  public List<Position> getOccupiedPositions() {
    List<Position> positions = new ArrayList<>();
    for (int i = 0; i < height; i++) {
      for (int j = 0; j < width; j++) {
        if (pattern[i][j])
          positions.add(new Position(i, j));
      }
    }
    return List.copyOf(positions);
  }
}