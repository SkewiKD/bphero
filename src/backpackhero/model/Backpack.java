package backpackhero.model;

import backpackhero.model.item.Item;
import java.util.ArrayList;
import java.util.List;

/**
 * Hero's backpack with grid-based storage.
 */
public class Backpack {
    private static final int INITIAL_ROWS = 3;
    private static final int INITIAL_COLS = 3;
    private static final int MAX_ROWS = 5;
    private static final int MAX_COLS = 7;
    
    private BackPackCell[][] grid;
    private int rows;
    private int cols;
    private List<Equipment> equipments;
    
    public Backpack() {
        this.rows = INITIAL_ROWS;
        this.cols = INITIAL_COLS;
        this.grid = new BackPackCell[MAX_ROWS][MAX_COLS];
        this.equipments = new ArrayList<>();
        
        for (int i = 0; i < MAX_ROWS; i++) {
            for (int j = 0; j < MAX_COLS; j++) {
                grid[i][j] = new BackPackCell();
            }
        }
    }
    
    public boolean addEquipment(Equipment equipment, int row, int col) {
        if (!canPlaceEquipment(equipment, row, col)) {
            return false;
        }
        
        placeEquipment(equipment, row, col);
        equipments.add(equipment);
        return true;
    }
    
    public boolean canPlaceEquipment(Equipment equipment, int row, int col) {
        Shape shape = equipment.getCurrentShape();
        
        for (Position pos : shape.getOccupiedPositions()) {
            int r = row + pos.row();
            int c = col + pos.col();
            
            if (r >= rows || c >= cols || r < 0 || c < 0) {
                return false;
            }
            
            if (grid[r][c].isOccupied()) {
                return false;
            }
        }
        return true;
    }
    
    private void placeEquipment(Equipment equipment, int row, int col) {
        equipment.setPosition(row, col);
        Shape shape = equipment.getCurrentShape();
        
        for (Position pos : shape.getOccupiedPositions()) {
            int r = row + pos.row();
            int c = col + pos.col();
            grid[r][c].setEquipment(equipment);
        }
    }
    
    public void removeEquipment(Equipment equipment) {
        clearEquipmentCells(equipment);
        equipments.remove(equipment);
    }
    
    private void clearEquipmentCells(Equipment equipment) {
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                if (grid[i][j].getEquipment() == equipment) {
                    grid[i][j].clear();
                }
            }
        }
    }
    
    public void expandBackpack(int additionalCells) {
        // Implementation depends on how cells are added
        // This could involve expanding rows or cols
    }
    
    public int getRows() {
        return rows;
    }
    
    public int getCols() {
        return cols;
    }
    
    public List<Equipment> getEquipments() {
        return new ArrayList<>(equipments);
    }
}
