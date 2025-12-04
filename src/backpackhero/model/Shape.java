package backpackhero.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** geometric shape pattern for items in backpack (immutable, value-based). */
public record Shape(int width, int height, boolean[][] pattern) {

  public Shape {
    Objects.requireNonNull(pattern, "pattern");
    if (width <= 0 || height <= 0)
      throw new IllegalArgumentException("Dimensions must be positive: " + width + "x" + height);
    if (pattern.length != height)
      throw new IllegalArgumentException("Pattern height mismatch: " + pattern.length + " vs " + height);

    boolean[][] copy = new boolean[height][width];
    for (int i = 0; i < height; i++) {
      boolean[] row = Objects.requireNonNull(pattern[i], "pattern[" + i + "] is null");
      if (row.length != width)
        throw new IllegalArgumentException("Pattern width mismatch at row " + i + ": " + row.length + " vs " + width);
      System.arraycopy(row, 0, copy[i], 0, width);
    }
    pattern = copy; // store defensive copy
  }

  /** defensive accessor: returns a deep copy to preserve immutability. */
  @Override
  public boolean[][] pattern() {
    boolean[][] out = new boolean[height][width];
    for (int i = 0; i < height; i++) {
      System.arraycopy(pattern[i], 0, out[i], 0, width);
    }
    return out;
  }

  /** 90° clockwise rotation. */
  public Shape rotate90() {
    // rotates the shape 90 degrees clockwise
    boolean[][] rotated = new boolean[width][height];
    for (int i = 0; i < height; i++) {
      for (int j = 0; j < width; j++) {
        rotated[j][height - 1 - i] = pattern[i][j];
      }
    }
    return new Shape(height, width, rotated);
  }

  /** returns a new Shape after 0..3 quarter turns. */
  public Shape rotated(int quarterTurns) {
    int t = Math.floorMod(quarterTurns, 4);
    Shape s = this;
    for (int k = 0; k < t; k++)
      s = s.rotate90();
    return s;
  }

  /**
   * relative coordinates (row,col) of occupied cells (unmodifiable view).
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