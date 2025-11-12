package backpackhero.model;

public class Shape {
    private final int width;
    private final int height;
    private final boolean[][] pattern;
    
    public Shape rotate90() {
        boolean[][] rotated = new boolean[width][height];
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                rotated[j][height - 1 - i] = pattern[i][j];
            }
        }
        return new Shape(height, width, rotated);
    }
}

