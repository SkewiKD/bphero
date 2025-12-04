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
        // initializes the dungeon with the specified number of floors
        floors = new ArrayList<>();
        for (int i = 0; i < numFloors; i++) {
            floors.add(new Floor(i + 1));
        }
        currentFloorIndex = 0;
    }

    public Floor getCurrentFloor() {
        // returns the current floor
        return floors.get(currentFloorIndex);
    }

    public boolean goToNextFloor() {
        // advances to the next floor if possible
        if (currentFloorIndex < floors.size() - 1) {
            currentFloorIndex++;
            return true;
        }
        return false;
    }

    public boolean isLastFloor() {
        // checks if the current floor is the last one
        return currentFloorIndex == floors.size() - 1;
    }

    public int getCurrentFloorIndex() {
        return currentFloorIndex;
    }
}
