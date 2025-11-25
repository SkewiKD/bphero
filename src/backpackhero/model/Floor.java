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

    private void generateRandomFloor() {
        int startR = RND.nextInt(MAX_ROWS);
        int startC = RND.nextInt(MAX_COLS);
        createRoom(RoomType.CORRIDOR, startR, startC);

        currentRoom = grid[startR][startC];
        currentRoom.setVisited(true);

        growDungeon();
        addExtraDoors();
        assignRoomTypes();
    }

    private void createRoom(RoomType type, int r, int c) {
        Room room = new Room(type, new Position(r, c));
        // Doors init to false
        room.setDoors(false, false, false, false);
        grid[r][c] = room;
        rooms.add(room);
    }

    private void growDungeon() {
        int targetRooms = 15 + RND.nextInt(15); // 15 to 30 rooms
        List<Room> active = new ArrayList<>();
        active.add(currentRoom);

        while (rooms.size() < targetRooms && !active.isEmpty()) {
            Room source = active.get(RND.nextInt(active.size()));
            if (!tryExpand(source, active)) {
                active.remove(source);
            }
        }
    }

    private boolean tryExpand(Room source, List<Room> active) {
        List<int[]> emptyNeighbors = getEmptyNeighbors(source);
        if (emptyNeighbors.isEmpty())
            return false;

        int[] next = emptyNeighbors.get(RND.nextInt(emptyNeighbors.size()));
        createRoom(RoomType.CORRIDOR, next[0], next[1]);
        Room newRoom = grid[next[0]][next[1]];

        connectRooms(source, newRoom);
        active.add(newRoom);
        return true;
    }

    private List<int[]> getEmptyNeighbors(Room room) {
        List<int[]> list = new ArrayList<>();
        int r = room.getPosition().row();
        int c = room.getPosition().col();
        int[][] dirs = { { -1, 0 }, { 1, 0 }, { 0, -1 }, { 0, 1 } };

        for (int[] d : dirs) {
            int nr = r + d[0];
            int nc = c + d[1];
            if (isValid(nr, nc) && grid[nr][nc] == null) {
                list.add(new int[] { nr, nc });
            }
        }
        return list;
    }

    private void connectRooms(Room r1, Room r2) {
        int dir = getDirection(r1.getPosition(), r2.getPosition());
        setDoor(r1, dir, true);
        setDoor(r2, getOppositeDir(dir), true);
    }

    private int getDirection(Position p1, Position p2) {
        if (p2.row() < p1.row())
            return 0; // UP
        if (p2.row() > p1.row())
            return 1; // DOWN
        if (p2.col() < p1.col())
            return 2; // LEFT
        return 3; // RIGHT
    }

    private void setDoor(Room room, int dir, boolean open) {
        boolean[] d = { room.hasDoor(0), room.hasDoor(1), room.hasDoor(2), room.hasDoor(3) };
        d[dir] = open;
        room.setDoors(d[0], d[1], d[2], d[3]);
    }

    private void addExtraDoors() {
        for (Room room : rooms) {
            if (RND.nextDouble() < 0.2) {
                tryConnectToExisting(room);
            }
        }
    }

    private void tryConnectToExisting(Room room) {
        int r = room.getPosition().row();
        int c = room.getPosition().col();
        int[][] dirs = { { -1, 0 }, { 1, 0 }, { 0, -1 }, { 0, 1 } };
        int dir = RND.nextInt(4);

        int nr = r + dirs[dir][0];
        int nc = c + dirs[dir][1];

        if (isValid(nr, nc) && grid[nr][nc] != null) {
            connectRooms(room, grid[nr][nc]);
        }
    }

    private void assignRoomTypes() {
        // Ensure Exit is far? Or just random not start
        Room exit = rooms.get(RND.nextInt(rooms.size()));
        while (exit == currentRoom) {
            exit = rooms.get(RND.nextInt(rooms.size()));
        }
        setType(exit, RoomType.EXIT);

        for (Room room : rooms) {
            if (room != currentRoom && room != exit) {
                maybeAssignType(room);
            }
        }
    }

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

    private void setType(Room old, RoomType type) {
        Room newRoom = new Room(type, old.getPosition());
        newRoom.setDoors(old.hasDoor(0), old.hasDoor(1), old.hasDoor(2), old.hasDoor(3));
        grid[old.getPosition().row()][old.getPosition().col()] = newRoom;
        rooms.set(rooms.indexOf(old), newRoom);
    }

    public boolean canMoveTo(int targetRow, int targetCol) {
        if (!isValid(targetRow, targetCol))
            return false;
        Room target = grid[targetRow][targetCol];
        if (target == null)
            return false;
        if (target == currentRoom)
            return true;
        return hasPath(currentRoom, target);
    }

    public boolean moveToRoom(int row, int col) {
        if (canMoveTo(row, col)) {
            currentRoom = grid[row][col];
            currentRoom.setVisited(true);
            return true;
        }
        return false;
    }

    private boolean isValid(int r, int c) {
        return r >= 0 && r < MAX_ROWS && c >= 0 && c < MAX_COLS;
    }

    private boolean hasPath(Room start, Room end) {
        boolean[][] visited = new boolean[MAX_ROWS][MAX_COLS];
        List<Room> queue = new ArrayList<>();
        queue.add(start);
        visited[start.getPosition().row()][start.getPosition().col()] = true;

        while (!queue.isEmpty()) {
            Room current = queue.remove(0);
            if (current == end)
                return true;
            processNeighbors(current, end, visited, queue);
        }
        return false;
    }

    private void processNeighbors(Room current, Room end, boolean[][] visited, List<Room> queue) {
        for (Room neighbor : getNeighbors(current)) {
            int nr = neighbor.getPosition().row();
            int nc = neighbor.getPosition().col();
            if (!visited[nr][nc]) {
                if (neighbor == end || neighbor.getType() == RoomType.CORRIDOR) {
                    visited[nr][nc] = true;
                    queue.add(neighbor);
                }
            }
        }
    }

    private List<Room> getNeighbors(Room room) {
        List<Room> neighbors = new ArrayList<>();
        int[][] dirs = { { -1, 0 }, { 1, 0 }, { 0, -1 }, { 0, 1 } };
        for (int i = 0; i < 4; i++) {
            checkNeighbor(room, i, dirs[i], neighbors);
        }
        return neighbors;
    }

    private void checkNeighbor(Room room, int dirIndex, int[] dirOffset, List<Room> neighbors) {
        if (!room.hasDoor(dirIndex))
            return;
        int nr = room.getPosition().row() + dirOffset[0];
        int nc = room.getPosition().col() + dirOffset[1];
        if (isValid(nr, nc)) {
            addIfConnected(grid[nr][nc], dirIndex, neighbors);
        }
    }

    private void addIfConnected(Room neighbor, int dirIndex, List<Room> neighbors) {
        if (neighbor != null) {
            int opposite = getOppositeDir(dirIndex);
            if (neighbor.hasDoor(opposite)) {
                neighbors.add(neighbor);
            }
        }
    }

    private int getOppositeDir(int dir) {
        return switch (dir) {
            case 0 -> 1;
            case 1 -> 0;
            case 2 -> 3;
            default -> 2;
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
