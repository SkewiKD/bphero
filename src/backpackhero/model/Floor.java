package backpackhero.model;

import java.util.ArrayList;
import java.util.List;

/**
 * represents a dungeon floor (room grid).
 * <p>
 * procedural generation (random walk):
 * 1. starts from a central room.
 * 2. "pushes" corridors randomly until enough rooms.
 * 3. adds extra doors (loops).
 * 4. assigns room types (enemy, treasure, etc.).
 */
public class Floor {
    private static final int MAX_ROWS = 5;
    private static final int MAX_COLS = 11;

    private Room[][] grid;
    private List<Room> rooms;
    private Room currentRoom;
    private int floorNumber;

    /**
     * creates a new floor.
     * 
     * @param floorNumber the floor number (1, 2, ...).
     */
    /**
     * creates a new floor.
     * 
     * @param floorNumber the floor number (1, 2, ...).
     */
    public Floor(int floorNumber) {
        // initializes the floor grid and generates the layout
        this.floorNumber = floorNumber;
        grid = new Room[MAX_ROWS][MAX_COLS];
        rooms = new ArrayList<>();
        generateHardcodedFloor(floorNumber);
    }

    private void generateHardcodedFloor(int floorNumber) {
        // selects a floor layout based on the floor number
        int layout = (floorNumber - 1) % 3 + 1;
        switch (layout) {
            case 1:
                generateFloor1();
                break;
            case 2:
                generateFloor2();
                break;
            case 3:
                generateFloor3();
                break;
            default:
                generateFloor1();
                break;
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
        var list = new ArrayList<backpackhero.model.item.Equipment>();
        // get 1 random item from LootTable
        List<backpackhero.model.item.Item> items = LootTable.offer(1);
        if (!items.isEmpty()) {
            list.add(new backpackhero.model.item.Equipment(items.get(0), 0));
        }
        room.setShopInventory(list);
    }

    private void initMerchantInventory(Room room) {
        // populates merchant shop with specific items
        var list = new ArrayList<backpackhero.model.item.Equipment>();
        // add some random items
        list.add(new backpackhero.model.item.Equipment(new backpackhero.model.item.Sword("Iron Sword", 10, 1), 0));
        list.add(new backpackhero.model.item.Equipment(new backpackhero.model.item.Shield("Iron Shield", 8, 1), 0));
        list.add(
                new backpackhero.model.item.Equipment(new backpackhero.model.item.HealthPotion("Small Potion", 10), 0));
        list.add(new backpackhero.model.item.Equipment(new backpackhero.model.item.ManaStone(5), 0));
        list.add(new backpackhero.model.item.Equipment(new backpackhero.model.item.Hatchet(4, 1), 0));
        room.setShopInventory(list);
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
     * checks if movement to (targetRow, targetCol) is possible.
     * uses a bfs to find a path passing only through corridors.
     * 
     * @return true if the cell is valid, contains a room, and is accessible.
     */
    public boolean canMoveTo(int targetRow, int targetCol) {
        // checks if movement to (targetRow, targetCol) is possible.
        // uses a bfs to find a path passing only through corridors.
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
        // BFS to check connectivity through corridors
        java.util.Queue<Room> queue = new java.util.LinkedList<>();
        java.util.Set<Room> visited = new java.util.HashSet<>();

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
     * moves the player to room (row, col) if possible.
     * marks the room as visited.
     */
    public boolean moveToRoom(int row, int col) {
        if (canMoveTo(row, col)) {
            currentRoom = grid[row][col];
            currentRoom.setVisited(true);
            return true;
        }
        return false;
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

    public int getFloorNumber() {
        return floorNumber;
    }
}
