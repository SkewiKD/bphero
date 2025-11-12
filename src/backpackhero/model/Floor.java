package backpackhero.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Models a floor of the dungeon and the list of rooms.
 */
public class Floor {
    private static final int MAX_ROWS = 5;
    private static final int MAX_COLS = 11;
    
    private Room[][] grid;
    private List<Room> rooms;
    private Room currentRoom;
    private int floorNumber;
    
    public Floor(int floorNumber) {
        this.floorNumber = floorNumber;
        this.grid = new Room[MAX_ROWS][MAX_COLS];
        this.rooms = new ArrayList<>();
        generateFloor();
    }
    
    private void generateFloor() {
        // Phase 1: hardcoded floor layout
        createRoom(RoomType.CORRIDOR, 0, 0);
        createRoom(RoomType.ENEMY, 1, 0);
        createRoom(RoomType.ENEMY, 2, 0);
        createRoom(RoomType.TREASURE, 1, 1);
        createRoom(RoomType.MERCHANT, 2, 1);
        createRoom(RoomType.HEALER, 3, 1);
        createRoom(RoomType.ENEMY, 3, 2);
        createRoom(RoomType.TREASURE, 4, 2);
        createRoom(RoomType.EXIT, 4, 3);
        
        currentRoom = rooms.get(0);
    }
    
    private void createRoom(RoomType type, int row, int col) {
        Room room = new Room(type, new Position(row, col));
        grid[row][col] = room;
        rooms.add(room);
    }
    
    public boolean moveToRoom(int row, int col) {
        if (row < 0 || row >= MAX_ROWS || col < 0 || col >= MAX_COLS) {
            return false;
        }
        
        Room target = grid[row][col];
        if (target == null) {
            return false;
        }
        
        // Check if path exists (simplified)
        currentRoom = target;
        currentRoom.setVisited(true);
        return true;
    }
    
    public Room getCurrentRoom() {
        return currentRoom;
    }
    
    public List<Room> getRooms() {
        return new ArrayList<>(rooms);
    }
    
    public Room[][] getGrid() {
        return grid;
    }
    
    public int getFloorNumber() {
        return floorNumber;
    }
}
