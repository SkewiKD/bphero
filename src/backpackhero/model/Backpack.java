package backpackhero.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import backpackhero.model.item.Equipment;

import backpackhero.model.item.ManaStone;

/**
 * Hero's backpack with grid-based storage.
 * - Zone active rectangulaire : démarre en 3x3, peut grandir jusqu'à 5x7.
 * - Occupation via Equipment -> getCurrentShape() (rotation incluse).
 * - Fournit applyPassivesTo(Hero) pour recalculer les passifs (ex: mana max).
 */
public final class Backpack {
  private static final int INITIAL_ROWS = 3;
  private static final int INITIAL_COLS = 3;
  private static final int MAX_ROWS = 5;
  private static final int MAX_COLS = 7;

  /**
   * Grille totale (MAX_ROWS x MAX_COLS), dont on n’active qu’un sous-rectangle
   * rows x cols.
   */
  private final BackPackCell[][] grid = new BackPackCell[MAX_ROWS][MAX_COLS];

  /** Hauteur/largeur ACTIVES (zone jouable). */
  private int rows = INITIAL_ROWS;
  private int cols = INITIAL_COLS;

  /** Positions des équipements. */
  private final Map<Equipment, Position> positions = new HashMap<>();

  public Backpack() {
    for (int r = 0; r < MAX_ROWS; r++) {
      for (int c = 0; c < MAX_COLS; c++) {
        grid[r][c] = new BackPackCell();
      }
    }
  }

  // Visibilité: public, dans Backpack.java

  /** Renvoie l'équipement occupant la case (r,c), ou null si vide. */
  public Equipment equipmentAt(int r, int c) {
    if (r < 0 || c < 0 || r >= MAX_ROWS || c >= MAX_COLS)
      return null;
    return grid[r][c].getEquipment();
  }

  /**
   * 
   * 
   * 
   * La case (r,c) est-elle dans la zone active ? (version actuelle: rectangle
   * rows×cols).
   */
  public boolean isActiveCell(int r, int c) {
    return (r >= 0 && r < rows && c >= 0 && c < cols); // quand tu passeras au modèle "cellule.active", adapte ici.
  }

  /** Dimensions maximales (pratique pour la vue). */
  public int maxRows() {
    return MAX_ROWS;
  }

  public int maxCols() {
    return MAX_COLS;
  }

  /** Place un équipement à (row,col) si possible. */
  public boolean addEquipment(Equipment equipment, int row, int col) {
    Objects.requireNonNull(equipment, "equipment");
    Position pos = new Position(row, col);
    if (!canPlaceEquipment(equipment, row, col))
      return false;
    placeEquipment(equipment, pos);
    positions.put(equipment, pos);
    return true;

  }

  boolean canPlaceEquipment(Equipment equipment, int row, int col) {
    Objects.requireNonNull(equipment, "equipment");
    Shape shape = equipment.getCurrentShape();

    for (Position pos : shape.getOccupiedPositions()) {
      int r = row + pos.row();
      int c = col + pos.col();
      if (!insideActive(r, c))
        return false;
      if (grid[r][c].isOccupied())
        return false;
    }
    return true;
  }

  /** Marque les cases occupées par equipment à la position donnée. */
  private void placeEquipment(Equipment equipment, Position topLeft) {
    Shape shape = equipment.getCurrentShape();
    int baseR = topLeft.row();
    int baseC = topLeft.col();
    for (Position pos : shape.getOccupiedPositions()) {
      int r = baseR + pos.row();
      int c = baseC + pos.col();
      grid[r][c].setEquipment(equipment);
    }
  }

  /** Retire un équipement (et libère les cases). */
  public void removeEquipment(Equipment equipment) {
    Objects.requireNonNull(equipment, "equipment");
    clearEquipmentCells(equipment);
    positions.remove(equipment);

  }

  /** Libère toutes les cases occupées par un équipement. */
  private void clearEquipmentCells(Equipment equipment) {
    for (int r = 0; r < rows; r++) {
      for (int c = 0; c < cols; c++) {

        if (grid[r][c].getEquipment() == equipment) {
          grid[r][c].clear();
        }
      }
    }
  }

  /*
   * Agrandit la zone ACTIVE en ajoutant jusqu’à additionalCells nouvelles cases.
   * Stratégie simple (débutant) :
   * - d’abord on étend les colonnes jusqu’à MAX_COLS,
   * - puis on étend les lignes jusqu’à MAX_ROWS.
   * La sélection fine + contiguïté viendront côté UI du level-up.
   */
  public void expandBackpack(int additionalCells) {
    if (additionalCells <= 0)
      throw new IllegalArgumentException("additionalCells must be > 0");
    while (additionalCells > 0 && cols < MAX_COLS) {
      int gain = rows;
      cols++;
      additionalCells -= gain;
    }
    while (additionalCells > 0 && rows < MAX_ROWS) {
      int gain = cols;
      rows++;
      additionalCells -= gain;
    }
  }

  /**
   * Recompute des passifs en fonction des items posés (à appeler après modif).
   */
  public void applyPassivesTo(Hero hero) {
    Objects.requireNonNull(hero, "hero");
    int maxMana = positions.keySet().stream()
        .map(Equipment::item)
        .filter(it -> it instanceof ManaStone)
        .mapToInt(it -> ((ManaStone) it).manaProvided())
        .sum();

    hero.setMaxMana(maxMana);
  }

  // Helpers
  private boolean insideActive(int r, int c) {
    return r >= 0 && c >= 0 && r < rows && c < cols;
  }

  // Getters
  public int getRows() {
    return rows;
  }

  public int getCols() {
    return cols;
  }

  /** Retourne la position d'un équipement dans le sac. */
  public Position getPosition(Equipment equipment) {
    return positions.get(equipment);
  }

  /** Insère une curse (rotation interdite), en recouvrant/jetant ce qui gêne. */
  public boolean insertCurse(backpackhero.model.item.Curse curse) {
    if (curse == null)
      return false;

    // rotation = 0 imposée
    var eqCurse = new Equipment(curse, 0);

    for (int r = 0; r < rows; r++) {
      for (int c = 0; c < cols; c++) {
        // vérifie juste les bornes actives pour éviter les OOB
        if (fitsInsideActive(eqCurse, r, c)) {
          // pose forcée: jette les items recouverts, puis pose la curse
          if (forceAddEquipment(eqCurse, r, c)) {
            return true;
          }
        }
      }
    }
    return false;
  }

  /** Bornes uniquement (ignore l’occupation), sur la zone active rows x cols. */
  private boolean fitsInsideActive(Equipment equipment, int baseR, int baseC) {
    var shape = equipment.getCurrentShape();
    for (var pos : shape.getOccupiedPositions()) {
      int r = baseR + pos.row();
      int c = baseC + pos.col();
      if (!insideActive(r, c))
        return false;
    }
    return true;
  }

  /**
   * Pose forcée à (row,col) : vérifie bornes, supprime les collisions, puis pose.
   */
  private boolean forceAddEquipment(Equipment equipment, int row, int col) {
    Objects.requireNonNull(equipment, "equipment");

    // 1) bornes (rotation déjà fixée dans equipment)
    Shape shape = equipment.getCurrentShape();
    for (Position pos : shape.getOccupiedPositions()) {
      int r = row + pos.row();
      int c = col + pos.col();
      if (!insideActive(r, c)) {
        return false;
      }
    }

    // 2) équipements à retirer (dédupliqués)
    List<Equipment> toRemove = new ArrayList<>();
    for (Position pos : shape.getOccupiedPositions()) {
      int r = row + pos.row();
      int c = col + pos.col();
      if (grid[r][c].isOccupied()) {
        Equipment existing = grid[r][c].getEquipment();
        if (existing != null && !toRemove.contains(existing)) {
          toRemove.add(existing);
        }
      }
    }

    // 3) retire les conflits via l'API existante
    for (Equipment eq : toRemove) {
      removeEquipment(eq);
    }

    // 4) pose l'équipement
    Position pos = new Position(row, col);
    placeEquipment(equipment, pos);
    positions.put(equipment, pos);
    return true;
  }

  public List<Equipment> getEquipments() {
    return List.copyOf(positions.keySet());
  }

}
