package backpackhero.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.Set;

import java.util.LinkedList;
import java.util.HashSet;

import backpackhero.model.item.Equipment;
import backpackhero.model.item.Item;

/**
 * Represents a dungeon floor containing a grid of interconnected rooms.
 * Uses hardcoded layouts (3 variations) based on floor number.
 * Provides pathfinding for movement validation through corridors.
 */
public class Floor {
    private static final int MAX_ROWS = 5;
    private static final int MAX_COLS = 11;

    private Room[][] grid;
    private List<Room> rooms;
    private Room currentRoom;
    private int floorNumber;

    /**
     * Generates a floor with the specified level number.
     * Layout cycles through 3 patterns based on floor number.
     *
     * @param floorNumber the floor's ordinal (1, 2, 3, ...)
     */
    public Floor(int floorNumber) {
        this.floorNumber = floorNumber;
        grid = new Room[MAX_ROWS][MAX_COLS];
        rooms = new ArrayList<>();
        generateHardcodedFloor(floorNumber);
    }

    private void generateHardcodedFloor(int floorNumber) {
        // selects a floor layout based on the floor number
        int layout = (floorNumber - 1) % 3 + 1;
        switch (layout) {
            case 1 -> generateFloor1();
            case 2 -> generateFloor2();
            case 3 -> generateFloor3();
            default -> generateFloor1();
        }
    }

    private void generateFloor1() {
        // floor 1: linear path
        createRoom(RoomType.CORRIDOR, 2, 1);
        currentRoom = grid[2][1];
        currentRoom.setVisited(true);

        createRoom(RoomType.ENEMY, 2, 2);
        createRoom(RoomType.CORRIDOR, 2, 3);
        createRoom(RoomType.TREASURE, 2, 4);
        createRoom(RoomType.MERCHANT, 2, 5);
        createRoom(RoomType.ENEMY, 2, 6);
        createRoom(RoomType.HEALER, 2, 7);
        createRoom(RoomType.ENEMY, 2, 8);
        createRoom(RoomType.TREASURE, 2, 9);
        createRoom(RoomType.EXIT, 2, 10);

        for (int c = 1; c < 10; c++) {
            connectRooms(grid[2][c], grid[2][c + 1]);
        }
    }

    private void generateFloor2() {
        createFloor2Rooms();
        connectFloor2Loop();
        connectFloor2Branches();
    }

    private void createFloor2Rooms() {
        createRoom(RoomType.CORRIDOR, 2, 2);
        currentRoom = grid[2][2];
        currentRoom.setVisited(true);

        createRoom(RoomType.ENEMY, 1, 2);
        createRoom(RoomType.TREASURE, 1, 3);
        createRoom(RoomType.MERCHANT, 2, 3);
        createRoom(RoomType.ENEMY, 3, 3);
        createRoom(RoomType.HEALER, 3, 2);
        createRoom(RoomType.TREASURE, 2, 1);
        createRoom(RoomType.ENEMY, 2, 4);
        createRoom(RoomType.EXIT, 2, 5);
    }

    private void connectFloor2Loop() {
        connectRooms(grid[2][2], grid[1][2]);
        connectRooms(grid[1][2], grid[1][3]);
        connectRooms(grid[1][3], grid[2][3]);
        connectRooms(grid[2][3], grid[3][3]);
        connectRooms(grid[3][3], grid[3][2]);
        connectRooms(grid[3][2], grid[2][2]);
    }

    private void connectFloor2Branches() {
        connectRooms(grid[2][2], grid[2][1]);
        connectRooms(grid[2][3], grid[2][4]);
        connectRooms(grid[2][4], grid[2][5]);
    }

    private void generateFloor3() {
        createFloor3Rooms();
        connectFloor3Cross();
    }

    private void createFloor3Rooms() {
        createRoom(RoomType.CORRIDOR, 2, 5);
        currentRoom = grid[2][5];
        currentRoom.setVisited(true);

        createRoom(RoomType.ENEMY, 1, 5);
        createRoom(RoomType.TREASURE, 0, 5);
        createRoom(RoomType.ENEMY, 3, 5);
        createRoom(RoomType.TREASURE, 4, 5);
        createRoom(RoomType.MERCHANT, 2, 4);
        createRoom(RoomType.ENEMY, 2, 3);
        createRoom(RoomType.HEALER, 2, 6);
        createRoom(RoomType.EXIT, 2, 7);
    }

    private void connectFloor3Cross() {
        // connects rooms in a cross pattern for floor 3
        connectRooms(grid[2][5], grid[1][5]);
        connectRooms(grid[1][5], grid[0][5]);
        connectRooms(grid[2][5], grid[3][5]);
        connectRooms(grid[3][5], grid[4][5]);
        connectRooms(grid[2][5], grid[2][4]);
        connectRooms(grid[2][4], grid[2][3]);
        connectRooms(grid[2][5], grid[2][6]);
        connectRooms(grid[2][6], grid[2][7]);
    }

    private void createRoom(RoomType type, int r, int c) {
        // creates a room at the specified position
        Room room = new Room(type, new Position(r, c));
        room.setDoors(false, false, false, false);
        grid[r][c] = room;
        rooms.add(room);

        if (type == RoomType.MERCHANT) {
            initMerchantInventory(room);
        } else if (type == RoomType.TREASURE) {
            initTreasureInventory(room);
        }
    }

    private void initTreasureInventory(Room room) {
        // populates treasure room with a random item
        var list = new ArrayList<Equipment>();
        List<Item> items = LootTable.offerTreasure(1);
        if (!items.isEmpty()) {
            list.add(new Equipment(items.get(0), 0));
        }
        room.setRoomInventory(list);
    }

    private void initMerchantInventory(Room room) {
        // populates merchant shop with random items from shop loot table
        var equipmentList = new ArrayList<Equipment>();
        var priceList = new ArrayList<Integer>();

        List<LootTable.ShopItem> shopItems = LootTable.offerShop(3);
        for (var shopItem : shopItems) {
            equipmentList.add(new Equipment(shopItem.item(), 0));
            priceList.add(shopItem.price());
        }
        room.setRoomInventory(equipmentList, priceList);
    }

    private void connectRooms(Room r1, Room r2) {
        // creates a two-way door connection between adjacent rooms
        Direction dir = getDirection(r1.getPosition(), r2.getPosition());
        if (dir != null) {
            r1.setDoor(dir, true);
            r2.setDoor(dir.opposite(), true);
        }
    }

    private Direction getDirection(Position p1, Position p2) {
        for (Direction dir : Direction.values()) {
            if (p1.moved(dir).equals(p2)) {
                return dir;
            }
        }
        return null;
    }

    private boolean isValid(Position p) {
        return p.row() >= 0 && p.row() < MAX_ROWS && p.col() >= 0 && p.col() < MAX_COLS;
    }

    /**
     * Checks whether movement to the target cell is possible.
     *
     * @param targetRow destination row
     * @param targetCol destination column
     * @return {@code true} if the room is reachable
     */
    public boolean canMoveTo(int targetRow, int targetCol) {
        Position targetPos = new Position(targetRow, targetCol);
        if (!isValid(targetPos))
            return false;

        Room target = grid[targetPos.row()][targetPos.col()];
        if (target == null)
            return false;
        if (target == currentRoom)
            return true;

        return isPathPossible(currentRoom, target);
    }

    private boolean isPathPossible(Room start, Room end) {
        Queue<Room> queue = new LinkedList<>();
        Set<Room> visited = new HashSet<>();

        queue.add(start);
        visited.add(start);

        while (!queue.isEmpty()) {
            Room curr = queue.poll();
            if (processNeighbors(curr, end, queue, visited)) {
                return true;
            }
        }
        return false;
    }

    private boolean processNeighbors(Room curr, Room end, java.util.Queue<Room> queue, java.util.Set<Room> visited) {
        for (Direction dir : Direction.values()) {
            if (curr.hasDoor(dir)) {
                if (checkNeighbor(curr, dir, end, queue, visited)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean checkNeighbor(Room curr, Direction dir, Room end, java.util.Queue<Room> queue,
            java.util.Set<Room> visited) {
        Position nextPos = curr.getPosition().moved(dir);
        if (!isValid(nextPos))
            return false;

        Room next = grid[nextPos.row()][nextPos.col()];
        if (next != null && next.hasDoor(dir.opposite())) {
            if (next == end)
                return true;

            if (next.getType() == RoomType.CORRIDOR && !visited.contains(next)) {
                visited.add(next);
                queue.add(next);
            }
        }
        return false;
    }

    /**
     * Attempts to move the hero to the specified room.
     * Marks the destination as visited if movement succeeds.
     *
     * @param row target row
     * @param col target column
     * @return {@code true} if movement succeeded
     */
    public boolean moveToRoom(int row, int col) {
        if (canMoveTo(row, col)) {
            currentRoom = grid[row][col];
            currentRoom.setVisited(true);
            return true;
        }
        return false;
    }

    /**
     * Returns the room the hero is currently in.
     *
     * @return current Room
     */
    public Room getCurrentRoom() {
        return currentRoom;
    }

    /**
     * Returns all rooms on this floor.
     *
     * @return copy of the room list
     */
    public List<Room> getRooms() {
        return new ArrayList<>(rooms);
    }

    /**
     * Returns the raw grid array.
     *
     * @return 2D Room array
     */
    public Room[][] getGrid() {
        return grid;
    }

    /**
     * Replaces the current room with a visited corridor.
     * Used after combat to "clear" enemy rooms.
     */
    public void clearCurrentRoom() {
        // replaces the current room with a visited corridor
        if (currentRoom == null)
            return;
        Room old = currentRoom;
        Room newRoom = new Room(RoomType.CORRIDOR, old.getPosition());
        // preserve doors
        for (Direction dir : Direction.values()) {
            newRoom.setDoor(dir, old.hasDoor(dir));
        }
        newRoom.setVisited(true);
        grid[old.getPosition().row()][old.getPosition().col()] = newRoom;
        rooms.set(rooms.indexOf(old), newRoom);
        currentRoom = newRoom;
    }

    /**
     * Returns this floor's number.
     *
     * @return floor number
     */
    public int getFloorNumber() {
        return floorNumber;
    }
}
