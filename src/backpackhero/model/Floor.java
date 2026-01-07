package backpackhero.model;

import java.util.ArrayList;
import java.util.List;
import java.util.LinkedList;
import java.util.HashSet;
import java.util.Queue;
import java.util.Set;

import backpackhero.model.item.Equipment;
import backpackhero.model.item.Item;
import backpackhero.model.item.Key;

/**
 * Represents a dungeon floor containing a grid of interconnected rooms.
 * Uses Randomized layouts based on floor number.
 * Provides pathfinding for movement validation through corridors.
 */
public class Floor {
    private static final int MAX_ROWS = 5;
    private static final int MAX_COLS = 11;

    private static final int OFFER_SHOP_VALUE = 3;
    private static final int OFFER_TREASURE_VALUE = 1;

    private Room[][] grid;
    private List<Room> rooms;
    private Room currentRoom;
    private int floorNumber;

    /**
     * Generates a floor with the specified level number.
     * Layout cycles through 3 patterns based on floor number.
     *
     * @param floorNumber the floor's ordinal (1, 2, 3, ...)
     * @param spawnKey    whether to spawn a key in a treasure room
     */
    public Floor(int floorNumber, boolean spawnKey) {
        this.floorNumber = floorNumber;
        grid = new Room[MAX_ROWS][MAX_COLS];
        rooms = new ArrayList<>();
        generateRandomFloor(floorNumber);
        if (spawnKey) {
            addKeyToRandomTreasure();
        }
    }

    /**
     * Generates a floor without a key.
     * 
     * @param floorNumber the floor's ordinal
     */
    public Floor(int floorNumber) {
        this(floorNumber, false);
    }

    private void generateRandomFloor(int floorNumber) {
        int branchCount = getBranchCountForFloor(floorNumber);
        while (true) {
            resetGrid();
            var mainPath = createMainPath();
            addBranches(mainPath, branchCount);
            if (rooms.size() >= 10)
                break; // Minimum 10 rooms to assign all types
        }
        assignRoomTypes();
        if (floorNumber >= 3) {
            addLockedBranch();
        }
    }

    private void addKeyToRandomTreasure() {
        var treasureRooms = new ArrayList<Room>();
        for (var room : rooms) {
            if (room.getType() == RoomType.TREASURE) {
                treasureRooms.add(room);
            }
        }
        if (!treasureRooms.isEmpty()) {
            var chosen = treasureRooms.get(Randoms.nextInt(treasureRooms.size()));
            chosen.addInventoryItem(new Equipment(new Key(), 0));
        }
    }

    private void resetGrid() {
        grid = new Room[MAX_ROWS][MAX_COLS];
        rooms.clear();
        currentRoom = null;
    }

    private int getBranchCountForFloor(int floorNumber) {
        return switch (floorNumber) {
            case 1 -> 3 + Randoms.nextInt(2); // 3-4 branches
            case 2 -> 4 + Randoms.nextInt(2); // 4-5 branches
            default -> 5 + Randoms.nextInt(3); // 5-7 branches
        };
    }

    private List<Position> createMainPath() {
        var path = new ArrayList<Position>();
        int row = 1 + Randoms.nextInt(3);
        int startCol = Randoms.nextInt(3);
        int endCol = 8 + Randoms.nextInt(3);

        for (int col = startCol; col <= endCol; col++) {
            createRoom(RoomType.CORRIDOR, row, col);
            path.add(new Position(row, col));
            if (col > startCol) {
                connectRooms(grid[row][col - 1], grid[row][col]);
            }
        }
        currentRoom = grid[row][startCol];
        currentRoom.setVisited(true);
        return path;
    }

    private void addBranches(List<Position> mainPath, int branchCount) {
        for (int i = 0; i < branchCount; i++) {
            var start = mainPath.get(1 + Randoms.nextInt(mainPath.size() - 2));
            int length = 1 + Randoms.nextInt(3);
            randomWalk(start, length);
        }
    }

    private void randomWalk(Position start, int steps) {
        var current = start;
        for (int i = 0; i < steps; i++) {
            var dir = pickRandomDirection();
            var next = current.moved(dir);
            if (!isValid(next) || grid[next.row()][next.col()] != null) {
                continue;
            }
            createRoom(RoomType.CORRIDOR, next.row(), next.col());
            connectRooms(grid[current.row()][current.col()], grid[next.row()][next.col()]);
            current = next;
        }
    }

    private Direction pickRandomDirection() {
        var dirs = Direction.values();
        return dirs[Randoms.nextInt(dirs.length)];
    }

    private void assignRoomTypes() {
        var available = getAssignablePositions();

        // 1. Place Exit first at the farthest dead-end
        Position exitPos = findFarthestDeadEnd();
        if (exitPos != null) {
            assignTypeAtPos(exitPos, RoomType.EXIT);
            available.remove(exitPos); // Don't use this spot for other things
        }

        // 2. Assign other types
        shufflePositions(available);
        assignType(available, 0, RoomType.MERCHANT);
        assignType(available, 1, RoomType.HEALER);
        assignType(available, 2, RoomType.TREASURE);
        assignType(available, 3, RoomType.TREASURE);

        // Guarantee minimum 3 enemies
        int enemyCount = 3;
        for (int i = 0; i < enemyCount; i++) {
            assignType(available, 4 + i, RoomType.ENEMY);
        }
    }

    private void assignTypeAtPos(Position pos, RoomType type) {
        var oldRoom = grid[pos.row()][pos.col()];
        var newRoom = new Room(type, pos);
        copyDoors(oldRoom, newRoom);
        replaceRoom(oldRoom, newRoom);
        initRoomInventory(newRoom, type);
    }

    private List<Position> getAssignablePositions() {
        var list = new ArrayList<Position>();
        for (var room : rooms) {
            if (room != currentRoom) {
                list.add(room.getPosition());
            }
        }
        return list;
    }

    private void shufflePositions(List<Position> list) {
        for (int i = list.size() - 1; i > 0; i--) {
            int j = Randoms.nextInt(i + 1);
            var temp = list.get(i);
            list.set(i, list.get(j));
            list.set(j, temp);
        }
    }

    private void assignType(List<Position> positions, int index, RoomType type) {
        if (index < positions.size()) {
            var pos = positions.get(index);
            var oldRoom = grid[pos.row()][pos.col()];
            var newRoom = new Room(type, pos);
            copyDoors(oldRoom, newRoom);
            replaceRoom(oldRoom, newRoom);
            initRoomInventory(newRoom, type);
        }
    }

    private void copyDoors(Room from, Room to) {
        for (Direction dir : Direction.values()) {
            to.setDoor(dir, from.hasDoor(dir));
        }
    }

    private void replaceRoom(Room oldRoom, Room newRoom) {
        var pos = newRoom.getPosition();
        grid[pos.row()][pos.col()] = newRoom;
        rooms.set(rooms.indexOf(oldRoom), newRoom);
    }

    private Position findFarthestDeadEnd() {
        Position farthest = null;
        int maxDist = 0;
        var spawnPos = currentRoom.getPosition();
        for (var room : rooms) {
            // Only consider corridors - don't overwrite assigned rooms
            if (room == currentRoom || room.getType() != RoomType.CORRIDOR) {
                continue;
            }
            // Only convert dead-ends to exits (rooms with exactly 1 connection)
            if (getConnectedCount(room) != 1) {
                continue;
            }
            var pos = room.getPosition();
            int dist = Math.abs(pos.row() - spawnPos.row()) + Math.abs(pos.col() - spawnPos.col());
            if (dist > maxDist) {
                maxDist = dist;
                farthest = pos;
            }
        }
        return farthest;
    }

    private int getConnectedCount(Room room) {
        int count = 0;
        for (Direction dir : Direction.values()) {
            if (room.hasDoor(dir))
                count++;
        }
        return count;
    }

    private void addLockedBranch() {
        var candidates = findBranchCandidates();
        if (candidates.isEmpty())
            return;
        var start = candidates.get(Randoms.nextInt(candidates.size()));
        var dir = findEmptyDirection(start);
        if (dir == null)
            return;
        createLockedGateAndBonus(start, dir);
    }

    private List<Position> findBranchCandidates() {
        var list = new ArrayList<Position>();
        for (var room : rooms) {
            if (findEmptyDirection(room.getPosition()) != null) {
                list.add(room.getPosition());
            }
        }
        return list;
    }

    private Direction findEmptyDirection(Position pos) {
        for (Direction dir : Direction.values()) {
            var next = pos.moved(dir);
            if (isValid(next) && grid[next.row()][next.col()] == null) {
                return dir;
            }
        }
        return null;
    }

    private void createLockedGateAndBonus(Position start, Direction dir) {
        var gatePos = start.moved(dir);
        createRoom(RoomType.LOCKED_GATE, gatePos.row(), gatePos.col());
        connectRooms(grid[start.row()][start.col()], grid[gatePos.row()][gatePos.col()]);
        var bonusPos = gatePos.moved(dir);
        if (isValid(bonusPos) && grid[bonusPos.row()][bonusPos.col()] == null) {
            // Random bonus room type
            RoomType[] bonusTypes = { RoomType.TREASURE, RoomType.MERCHANT, RoomType.EXIT };
            var bonusType = bonusTypes[Randoms.nextInt(bonusTypes.length)];
            createRoom(bonusType, bonusPos.row(), bonusPos.col());
            connectRooms(grid[gatePos.row()][gatePos.col()], grid[bonusPos.row()][bonusPos.col()]);
        }
    }

    private void createRoom(RoomType type, int r, int c) {
        var room = new Room(type, new Position(r, c));
        room.setDoors(false, false, false, false);
        grid[r][c] = room;
        rooms.add(room);
        initRoomInventory(room, type);
    }

    private void initRoomInventory(Room room, RoomType type) {
        if (type == RoomType.MERCHANT) {
            initMerchantInventory(room);
        } else if (type == RoomType.TREASURE) {
            initTreasureInventory(room);
        }
    }

    private void initTreasureInventory(Room room) {
        var list = new ArrayList<Equipment>();
        var items = LootTable.offerTreasure(OFFER_TREASURE_VALUE);
        for (Item item : items) {
            list.add(new Equipment(item, 0));
        }
        room.setRoomInventory(list);
    }

    private void initMerchantInventory(Room room) {
        var equipmentList = new ArrayList<Equipment>();
        var priceList = new ArrayList<Integer>();

        var shopItems = LootTable.offerShop(OFFER_SHOP_VALUE);
        for (var shopItem : shopItems) {
            equipmentList.add(new Equipment(shopItem.item(), 0));
            priceList.add(shopItem.price());
        }
        room.setRoomInventory(equipmentList, priceList);
    }

    private void connectRooms(Room r1, Room r2) {
        var dir = getDirection(r1.getPosition(), r2.getPosition());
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
        var targetPos = new Position(targetRow, targetCol);
        if (!isValid(targetPos))
            return false;

        var target = grid[targetPos.row()][targetPos.col()];
        if (target == null)
            return false;
        if (target == currentRoom)
            return true;

        return isPathPossible(currentRoom, target);
    }

    private boolean isPathPossible(Room start, Room end) {
        var queue = new LinkedList<Room>();
        var visited = new HashSet<Room>();

        queue.add(start);
        visited.add(start);

        while (!queue.isEmpty()) {
            var curr = queue.poll();
            if (processNeighbors(curr, end, queue, visited)) {
                return true;
            }
        }
        return false;
    }

    private boolean processNeighbors(Room curr, Room end, Queue<Room> queue, Set<Room> visited) {
        for (Direction dir : Direction.values()) {
            if (curr.hasDoor(dir)) {
                if (checkNeighbor(curr, dir, end, queue, visited)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean checkNeighbor(Room curr, Direction dir, Room end, Queue<Room> queue,
            Set<Room> visited) {
        var nextPos = curr.getPosition().moved(dir);
        if (!isValid(nextPos))
            return false;

        var next = grid[nextPos.row()][nextPos.col()];
        if (next != null && next.hasDoor(dir.opposite())) {
            if (next == end)
                return true;

            var type = next.getType();
            boolean canTraverse = type != RoomType.ENEMY && type != RoomType.LOCKED_GATE;
            if (canTraverse && !visited.contains(next)) {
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
     * Returns the room at the specified grid position.
     *
     * @param r row
     * @param c column
     * @return Room at (r, c) or null if out of bounds
     */
    public Room roomAt(int r, int c) {
        if (r < 0 || c < 0 || r >= MAX_ROWS || c >= MAX_COLS)
            return null;
        return grid[r][c];
    }

    /**
     * Returns the raw grid array.
     *
     * @return 2D Room array
     */
    public Room[][] getGrid() {
        var copy = new Room[MAX_ROWS][MAX_COLS];
        for (int r = 0; r < MAX_ROWS; r++) {
            System.arraycopy(grid[r], 0, copy[r], 0, MAX_COLS);
        }
        return copy;
    }

    /**
     * Replaces the current room with a visited corridor.
     * Used after combat to "clear" enemy rooms.
     */
    public void clearCurrentRoom() {
        if (currentRoom == null)
            return;
        var old = currentRoom;
        var newRoom = new Room(RoomType.CORRIDOR, old.getPosition());
        copyDoors(old, newRoom);
        newRoom.setVisited(true);
        replaceRoom(old, newRoom);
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

    /**
     * Unlocks the current LOCKED_GATE room, converting it to a CORRIDOR.
     * Preserves doors and marks as visited.
     */
    public void unlockGate() {
        if (currentRoom == null || currentRoom.getType() != RoomType.LOCKED_GATE) {
            return;
        }
        var old = currentRoom;
        var newRoom = new Room(RoomType.CORRIDOR, old.getPosition());
        copyDoors(old, newRoom);
        newRoom.setVisited(true);
        replaceRoom(old, newRoom);
        currentRoom = newRoom;
    }
}
