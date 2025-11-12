package backpackhero.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Dungeon containing multiple floors.
 */
public class Dungeon {
    private List<Floor> floors;
    private int currentFloorIndex;
    
    public Dungeon(int numFloors) {
        this.floors = new ArrayList<>();
        for (int i = 0; i < numFloors; i++) {
            floors.add(new Floor(i));
        }
        this.currentFloorIndex = 0;
    }
    
    public Floor getCurrentFloor() {
        return floors.get(currentFloorIndex);
    }
    
    public boolean goToNextFloor() {
        if (currentFloorIndex < floors.size() - 1) {
            currentFloorIndex++;
            return true;
        }
        return false;
    }
    
    public boolean isLastFloor() {
        return currentFloorIndex == floors.size() - 1;
    }
    
    public int getCurrentFloorIndex() {
        return currentFloorIndex;
    }
}
