package backpackhero.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Représente un étage du donjon (grille de salles).
 * <p>
 * La génération est procédurale (Random Walk) :
 * 1. On part d'une salle centrale.
 * 2. On "pousse" des couloirs aléatoirement jusqu'à avoir assez de salles.
 * 3. On ajoute des portes supplémentaires (boucles).
 * 4. On assigne les types de salles (Ennemi, Trésor, etc.).
 */
public class Floor {
    private static final int MAX_ROWS = 5;
    private static final int MAX_COLS = 11;

    private Room[][] grid;
    private List<Room> rooms;
    private Room currentRoom;
    private int floorNumber;

    /**
     * Crée un nouvel étage.
     * 
     * @param floorNumber Le numéro de l'étage (1, 2, ...).
     */
    public Floor(int floorNumber) {
        this.floorNumber = floorNumber;
        grid = new Room[MAX_ROWS][MAX_COLS];
        rooms = new ArrayList<>();
        generateRandomFloor();
    }

    /**
     * Orchestre la génération complète de l'étage.
     * 1. Place une salle de départ aléatoire.
     * 2. Étend le donjon (growDungeon).
     * 3. Ajoute des connexions supplémentaires (addExtraDoors).
     * 4. Assigne les types de salles (assignRoomTypes).
     */
    private void generateRandomFloor() {
        int startR = Randoms.nextInt(MAX_ROWS);
        int startC = Randoms.nextInt(MAX_COLS);
        createRoom(RoomType.CORRIDOR, startR, startC);

        currentRoom = grid[startR][startC];
        currentRoom.setVisited(true);

        growDungeon();
        addExtraDoors();
        assignRoomTypes();
    }

    /**
     * Crée et place une salle dans la grille.
     * Initialise les portes à "fermées".
     */
    private void createRoom(RoomType type, int r, int c) {
        Room room = new Room(type, new Position(r, c));
        // Doors init to false
        room.setDoors(false, false, false, false);
        grid[r][c] = room;
        rooms.add(room);
    }

    /**
     * Boucle principale de génération (Random Walk).
     * Tant qu'on n'a pas atteint le nombre cible de salles :
     * 1. Choisit une salle existante au hasard ("source").
     * 2. Essaie de créer une nouvelle salle adjacente ("tryExpand").
     * 3. Si impossible (bloqué), retire la source de la liste active.
     */
    private void growDungeon() {
        int targetRooms = 15 + Randoms.nextInt(15); // 15 to 30 rooms
        List<Room> active = new ArrayList<>();
        active.add(currentRoom);

        while (rooms.size() < targetRooms && !active.isEmpty()) {
            Room source = active.get(Randoms.nextInt(active.size()));
            if (!tryExpand(source, active)) {
                active.remove(source);
            }
        }
    }

    /**
     * Tente d'ajouter une nouvelle salle adjacente à la source.
     * 
     * @return true si une salle a été créée, false si aucun espace libre adjacent.
     */
    private boolean tryExpand(Room source, List<Room> active) {
        List<Position> emptyNeighbors = getEmptyNeighbors(source);
        if (emptyNeighbors.isEmpty())
            return false;

        Position nextPos = emptyNeighbors.get(Randoms.nextInt(emptyNeighbors.size()));
        createRoom(RoomType.CORRIDOR, nextPos.row(), nextPos.col());
        Room newRoom = grid[nextPos.row()][nextPos.col()];

        connectRooms(source, newRoom);
        active.add(newRoom);
        return true;
    }

    /**
     * Trouve les positions adjacentes libres (sans salle) autour d'une salle.
     */
    private List<Position> getEmptyNeighbors(Room room) {
        List<Position> list = new ArrayList<>();
        Position currentPos = room.getPosition();

        for (Direction dir : Direction.values()) {
            Position neighborPos = currentPos.moved(dir);
            if (isValid(neighborPos) && grid[neighborPos.row()][neighborPos.col()] == null) {
                list.add(neighborPos);
            }
        }
        return list;
    }

    /**
     * Connecte deux salles adjacentes en ouvrant les portes correspondantes.
     * (Ex: Porte HAUT de r1 et Porte BAS de r2).
     */
    private void connectRooms(Room r1, Room r2) {
        Direction dir = getDirection(r1.getPosition(), r2.getPosition());
        if (dir != null) {
            r1.setDoor(dir, true);
            r2.setDoor(dir.opposite(), true);
        }
    }

    /**
     * Détermine la direction pour aller de p1 à p2 (si adjacents).
     * 
     * @return La direction ou null si non adjacents.
     */
    private Direction getDirection(Position p1, Position p2) {
        for (Direction dir : Direction.values()) {
            if (p1.moved(dir).equals(p2)) {
                return dir;
            }
        }
        return null; // Should not happen if adjacent
    }

    /**
     * Ajoute aléatoirement des portes supplémentaires entre salles existantes
     * pour créer des boucles et éviter un donjon trop linéaire.
     */
    private void addExtraDoors() {
        for (Room room : rooms) {
            if (Randoms.nextDouble() < 0.2) {
                tryConnectToExisting(room);
            }
        }
    }

    /**
     * Essaie de connecter une salle à un voisin existant (non connecté).
     */
    private void tryConnectToExisting(Room room) {
        Position currentPos = room.getPosition();
        // Pick a random direction
        Direction[] dirs = Direction.values();
        Direction dir = dirs[Randoms.nextInt(dirs.length)];

        Position neighborPos = currentPos.moved(dir);

        if (isValid(neighborPos) && grid[neighborPos.row()][neighborPos.col()] != null) {
            connectRooms(room, grid[neighborPos.row()][neighborPos.col()]);
        }
    }

    /**
     * Assigne les types spéciaux (Sortie, Ennemi, Trésor...) aux salles.
     * La sortie est placée loin du départ (aléatoirement pour l'instant).
     */
    private void assignRoomTypes() {
        // Ensure Exit is far? Or just random not start
        Room exit = rooms.get(Randoms.nextInt(rooms.size()));
        while (exit == currentRoom) {
            exit = rooms.get(Randoms.nextInt(rooms.size()));
        }
        setType(exit, RoomType.EXIT);

        for (Room room : rooms) {
            if (room != currentRoom && room != exit) {
                maybeAssignType(room);
            }
        }
    }

    /**
     * Roule les dés pour déterminer le type d'une salle.
     */
    private void maybeAssignType(Room room) {
        double roll = Randoms.nextDouble();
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

    /**
     * Remplace une salle par une nouvelle du type donné (en préservant les portes).
     */
    private void setType(Room old, RoomType type) {
        Room newRoom = new Room(type, old.getPosition());
        // Preserve doors
        for (Direction dir : Direction.values()) {
            newRoom.setDoor(dir, old.hasDoor(dir));
        }
        grid[old.getPosition().row()][old.getPosition().col()] = newRoom;
        rooms.set(rooms.indexOf(old), newRoom);
    }

    /**
     * Vérifie si le déplacement vers (targetRow, targetCol) est possible.
     * 
     * @return true si la case est valide, contient une salle, et est accessible
     *         (chemin ou adjacence).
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
        return hasPath(currentRoom, target);
    }

    /**
     * Déplace le joueur vers la salle (row, col) si possible.
     * Marque la salle comme visitée.
     */
    public boolean moveToRoom(int row, int col) {
        if (canMoveTo(row, col)) {
            currentRoom = grid[row][col];
            currentRoom.setVisited(true);
            return true;
        }
        return false;
    }

    private boolean isValid(Position p) {
        return p.row() >= 0 && p.row() < MAX_ROWS && p.col() >= 0 && p.col() < MAX_COLS;
    }

    /**
     * Vérifie s'il existe un chemin (BFS) entre start et end en passant par des
     * portes ouvertes.
     */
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

    /**
     * Récupère les voisins connectés (accessibles via une porte).
     * <p>
     * Pour chaque direction (HAUT, BAS, GAUCHE, DROITE) :
     * 1. Vérifie si la pièce actuelle a une porte dans cette direction.
     * 2. Calcule la position voisine avec `pos.moved(dir)`.
     * 3. Vérifie si la position est valide et s'il y a une pièce.
     * 4. Vérifie si la pièce voisine a une porte opposée (connexion
     * bidirectionnelle).
     */
    private List<Room> getNeighbors(Room room) {
        List<Room> neighbors = new ArrayList<>();
        Position currentPos = room.getPosition();

        for (Direction dir : Direction.values()) {
            // On ne peut aller que là où il y a une porte ouverte
            if (room.hasDoor(dir)) {
                Position neighborPos = currentPos.moved(dir);

                if (isValid(neighborPos)) {
                    Room neighbor = grid[neighborPos.row()][neighborPos.col()];
                    // Si le voisin existe et a une porte en face (connexion valide)
                    if (neighbor != null && neighbor.hasDoor(dir.opposite())) {
                        neighbors.add(neighbor);
                    }
                }
            }
        }
        return neighbors;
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
