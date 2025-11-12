package backpackhero.model;

import java.util.Objects;

/**
 * Geometric shape pattern for items in backpack.
 * Immutable structure defining which cells are occupied.
 */
public record Shape(int width, int height, boolean[][] pattern) {
    
    public Shape {
        Objects.requireNonNull(pattern, "Pattern cannot be null");
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Dimensions must be positive: " + width + "x" + height);
        }
        if (pattern.length != height) {
            throw new IllegalArgumentException("Pattern height mismatch: " + pattern.length + " vs " + height);
        }
        for (int i = 0; i < height; i++) {
            if (pattern[i].length != width) {
                throw new IllegalArgumentException("Pattern width mismatch at row " + i);
            }
        }
    }
    
    /**
     * Rotates shape 90° clockwise.
     * 
     * @return new rotated shape
     */
    public Shape rotate90() {
        boolean[][] rotated = new boolean[width][height];
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                rotated[j][height - 1 - i] = pattern[i][j];
            }
        }
        return new Shape(height, width, rotated);
    }
    
    /**
     * Gets relative coordinates of occupied cells.
     * 
     * @return list of (row, col) offsets from top-left corner
     */
    public java.util.List<Position> getOccupiedPositions() {
        java.util.List<Position> positions = new java.util.ArrayList<>();
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                if (pattern[i][j]) {
                    positions.add(new Position(i, j));
                }
            }
        }
        return positions;
    }

	public Object getRotatedPattern(int rotation) {
		// TODO Auto-generated method stub
		return null;
	}
}
