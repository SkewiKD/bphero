package backpackhero.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Floor {
    private static final int MAX_ROWS = 5;
    private static final int MAX_COLS = 11;
    private static final Random RND = new Random();

    private Room[][] grid;
    private List<Room> rooms;
    private Room currentRoom;
    private int floorNumber;

    public Floor(int floorNumber) {
        this.floorNumber = floorNumber;
        grid = new Room[MAX_ROWS][MAX_COLS];
        rooms = new ArrayList<>();
        generateRandomFloor();
    }

    // Generates a new random floor layout
    private void generateRandomFloor() {
        // 1. Pick a random starting position
        int startR = RND.nextInt(MAX_ROWS);
        int startC = RND.nextInt(MAX_COLS);
        createRoom(RoomType.CORRIDOR, startR, startC);

        // 2. Set the starting room as current and visited
        currentRoom = grid[startR][startC];
        currentRoom.setVisited(true);

        // 3. Grow the dungeon from the start room
        growDungeon();

        // 4. Add random extra connections between existing rooms
        addExtraDoors();

        // 5. Assign specific types (enemies, treasures, etc.) to rooms
        assignRoomTypes();
    }

    // Creates a room at the specified coordinates
    private void createRoom(RoomType type, int r, int c) {
        Room room = new Room(type, new Position(r, c));
        // Initialize with no doors
        room.setDoors(false, false, false, false);
        grid[r][c] = room;
        rooms.add(room);
    }

    // Expands the dungeon using a variation of Prim's algorithm
    private void growDungeon() {
        int targetRooms = 15 + RND.nextInt(15); // Target between 15 and 30 rooms
        List<Room> active = new ArrayList<>();
        active.add(currentRoom);

        // Continue expanding until target size is reached or no more expansion possible
        while (rooms.size() < targetRooms && !active.isEmpty()) {
            // Pick a random active room to expand from
            Room source = active.get(RND.nextInt(active.size()));
            if (!tryExpand(source, active)) {
                // If cannot expand from here, remove from active list
                active.remove(source);
            }
        }
    }

    // Attempts to create a new neighbor room
    private boolean tryExpand(Room source, List<Room> active) {
        // 1. Find all valid empty neighboring cells
        List<int[]> emptyNeighbors = getEmptyNeighbors(source);
        if (emptyNeighbors.isEmpty())
            return false;

        // 2. Pick one random empty neighbor
        int[] next = emptyNeighbors.get(RND.nextInt(emptyNeighbors.size()));

        // 3. Create a new corridor room there
        createRoom(RoomType.CORRIDOR, next[0], next[1]);
        Room newRoom = grid[next[0]][next[1]];

        // 4. Connect the new room to the source room
        connectRooms(source, newRoom);

        // 5. Add new room to active list for future expansion
        active.add(newRoom);
        return true;
    }

    // Returns a list of coordinates for empty neighbors
    private List<int[]> getEmptyNeighbors(Room room) {
        List<int[]> list = new ArrayList<>();
        int r = room.getPosition().row();
        int c = room.getPosition().col();
        int[][] dirs = { { -1, 0 }, { 1, 0 }, { 0, -1 }, { 0, 1 } };

        for (int[] d : dirs) {
            int nr = r + d[0];
            int nc = c + d[1];
            // Check if coordinate is valid and cell is empty
            if (isValid(nr, nc) && grid[nr][nc] == null) {
                list.add(new int[] { nr, nc });
            }
        }
        return list;
    }

    // Connects two adjacent rooms with doors
    private void connectRooms(Room r1, Room r2) {
        int dir = getDirection(r1.getPosition(), r2.getPosition());
        // Open door in r1 towards r2
        setDoor(r1, dir, true);
        // Open door in r2 towards r1 (opposite direction)
        setDoor(r2, getOppositeDir(dir), true);
    }

    // Determines direction from p1 to p2
    private int getDirection(Position p1, Position p2) {
        if (p2.row() < p1.row())
            return 0; // UP
        if (p2.row() > p1.row())
            return 1; // DOWN
        if (p2.col() < p1.col())
            return 2; // LEFT
        return 3; // RIGHT
    }

    // Updates the door status of a room
    private void setDoor(Room room, int dir, boolean open) {
        boolean[] d = { room.hasDoor(0), room.hasDoor(1), room.hasDoor(2), room.hasDoor(3) };
        d[dir] = open;
        room.setDoors(d[0], d[1], d[2], d[3]);
    }

    // Adds random extra connections to create loops
    private void addExtraDoors() {
        for (Room room : rooms) {
            // 10% chance to try adding an extra door
            if (RND.nextDouble() < 0.1) {
                tryConnectToExisting(room);
            }
        }
    }

    // Tries to connect a room to an existing neighbor
    private void tryConnectToExisting(Room room) {
        int r = room.getPosition().row();
        int c = room.getPosition().col();
        int[][] dirs = { { -1, 0 }, { 1, 0 }, { 0, -1 }, { 0, 1 } };
        int dir = RND.nextInt(4);

        int nr = r + dirs[dir][0];
        int nc = c + dirs[dir][1];

        // If neighbor exists, connect them
        if (isValid(nr, nc) && grid[nr][nc] != null) {
            connectRooms(room, grid[nr][nc]);
        }
    }

    // Assigns special types to the generated rooms
    private void assignRoomTypes() {
        // 1. Pick a random room for the Exit (ensure it's not the start)
        Room exit = rooms.get(RND.nextInt(rooms.size()));
        while (exit == currentRoom) {
            exit = rooms.get(RND.nextInt(rooms.size()));
        }
        setType(exit, RoomType.EXIT);

        // 2. Iterate through other rooms and assign types randomly
        for (Room room : rooms) {
            if (room != currentRoom && room != exit) {
                maybeAssignType(room);
            }
        }
    }

    // Randomly assigns a type to a room based on probabilities
    private void maybeAssignType(Room room) {
        double roll = RND.nextDouble();
        if (roll < 0.15)
            setType(room, RoomType.ENEMY);
        else if (roll < 0.25)
            setType(room, RoomType.TREASURE);
        else if (roll < 0.30)
            setType(room, RoomType.MERCHANT);
        else if (roll < 0.35)
            setType(room, RoomType.HEALER);
        else if (roll < 0.40)
            setType(room, RoomType.SURPRISE);
        else if (roll < 0.45)
            setType(room, RoomType.LOCKED_GATE);
    }

    // Changes the type of a room (replaces the object)
    private void setType(Room old, RoomType type) {
        Room newRoom = new Room(type, old.getPosition());
        // Preserve existing doors
        newRoom.setDoors(old.hasDoor(0), old.hasDoor(1), old.hasDoor(2), old.hasDoor(3));
        grid[old.getPosition().row()][old.getPosition().col()] = newRoom;
        rooms.set(rooms.indexOf(old), newRoom);
    }

    // Checks if a move to target coordinates is valid
    public boolean canMoveTo(int targetRow, int targetCol) {
        if (!isValid(targetRow, targetCol))
            return false;
        Room target = grid[targetRow][targetCol];
        if (target == null)
            return false;
        if (target == currentRoom)
            return true;
        // Check if there is a valid path to the target
        return hasPath(currentRoom, target);
    }

    // Moves the player to the target room if valid
    public boolean moveToRoom(int row, int col) {
        if (canMoveTo(row, col)) {
            currentRoom = grid[row][col];
            currentRoom.setVisited(true);
            return true;
        }
        return false;
    }

    // Checks if coordinates are within grid bounds
    private boolean isValid(int r, int c) {
        return r >= 0 && r < MAX_ROWS && c >= 0 && c < MAX_COLS;
    }

    // BFS to check if a path exists between start and end
    private boolean hasPath(Room start, Room end) {
        boolean[][] visited = new boolean[MAX_ROWS][MAX_COLS];
        List<Room> queue = new ArrayList<>();

        // Initialize BFS
        queue.add(start);
        visited[start.getPosition().row()][start.getPosition().col()] = true;

        while (!queue.isEmpty()) {
            Room current = queue.remove(0);
            if (current == end)
                return true;
            // Add valid neighbors to queue
            processNeighbors(current, end, visited, queue);
        }
        return false;
    }

    // Processes neighbors for BFS
    private void processNeighbors(Room current, Room end, boolean[][] visited, List<Room> queue) {
        for (Room neighbor : getNeighbors(current)) {
            int nr = neighbor.getPosition().row();
            int nc = neighbor.getPosition().col();
            if (!visited[nr][nc]) {
                // Constraint: Can only pass through CORRIDORS (unless it's the destination)
                if (neighbor == end || neighbor.getType() == RoomType.CORRIDOR) {
                    visited[nr][nc] = true;
                    queue.add(neighbor);
                }
            }
        }
    }

    // Gets connected neighbors (respecting doors)
    private List<Room> getNeighbors(Room room) {
        List<Room> neighbors = new ArrayList<>();
        int[][] dirs = { { -1, 0 }, { 1, 0 }, { 0, -1 }, { 0, 1 } };
        for (int i = 0; i < 4; i++) {
            checkNeighbor(room, i, dirs[i], neighbors);
        }
        return neighbors;
    }

    // Checks a specific direction for a connected neighbor
    private void checkNeighbor(Room room, int dirIndex, int[] dirOffset, List<Room> neighbors) {
        // Must have a door in this direction
        if (!room.hasDoor(dirIndex))
            return;

        int nr = room.getPosition().row() + dirOffset[0];
        int nc = room.getPosition().col() + dirOffset[1];

        if (isValid(nr, nc)) {
            addIfConnected(grid[nr][nc], dirIndex, neighbors);
        }
    }

    // Adds neighbor if it has a matching door
    private void addIfConnected(Room neighbor, int dirIndex, List<Room> neighbors) {
        if (neighbor != null) {
            int opposite = getOppositeDir(dirIndex);
            // Neighbor must have a door facing back
            if (neighbor.hasDoor(opposite)) {
                neighbors.add(neighbor);
            }
        }
    }

    // Returns the opposite direction index
    private int getOppositeDir(int dir) {
        return switch (dir) {
            case 0 -> 1; // UP -> DOWN
            case 1 -> 0; // DOWN -> UP
            case 2 -> 3; // LEFT -> RIGHT
            default -> 2; // RIGHT -> LEFT
        };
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
