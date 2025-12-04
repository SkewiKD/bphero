package backpackhero.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import backpackhero.model.item.Equipment;
import backpackhero.model.item.Curse;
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
   * Grille d'équipements. Null si vide.
   */
  private final Equipment[][] grid = new Equipment[MAX_ROWS][MAX_COLS];

  /**
   * Grille d'activation (cases débloquées).
   */
  private final boolean[][] activeCells = new boolean[MAX_ROWS][MAX_COLS];

  /** Positions des équipements. */
  private final Map<Equipment, Position> positions = new HashMap<>();

  public Backpack() {
    // Initialisation : zone 3x3 active (0,0 à 2,2)
    for (int r = 0; r < INITIAL_ROWS; r++) {
      for (int c = 0; c < INITIAL_COLS; c++) {
        activeCells[r][c] = true;
      }
    }
  }

  // Visibilité: public, dans Backpack.java

  /** Renvoie l'équipement occupant la case (r,c), ou null si vide. */
  public Equipment equipmentAt(int r, int c) {
    if (r < 0 || c < 0 || r >= MAX_ROWS || c >= MAX_COLS)
      return null;
    return grid[r][c];
  }

  /**
   * La case (r,c) est-elle dans la zone active ?
   */
  public boolean isActiveCell(int r, int c) {
    if (r < 0 || c < 0 || r >= MAX_ROWS || c >= MAX_COLS)
      return false;
    return activeCells[r][c];
  }

  /** Active une case spécifique (pour le level up). */
  public void activateCell(int r, int c) {
    if (r >= 0 && c >= 0 && r < MAX_ROWS && c < MAX_COLS) {
      activeCells[r][c] = true;
    }
  }

  /**
   * Vérifie si la case (r,c) est adjacente (H/B/G/D) à au moins une case active.
   * Utile pour valider l'expansion.
   */
  public boolean isAdjacentToActive(int r, int c) {
    if (r < 0 || c < 0 || r >= MAX_ROWS || c >= MAX_COLS)
      return false;

    for (Direction dir : Direction.values()) {
      if (isActiveCell(r + dir.rowOffset(), c + dir.colOffset())) {
        return true;
      }
    }

    return false;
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
    // Cas spécial : l'équipement est de l'or
    switch (equipment.item()) {
      case backpackhero.model.item.Gold g -> {
        if (addGoldAmount(g.getAmount())) {
          return true;
        }
      }
      default -> {
      }
    }

    Position pos = new Position(row, col);
    if (!canPlaceEquipment(equipment, row, col))
      return false;
    placeEquipment(equipment, pos);
    positions.put(equipment, pos);
    return true;
  }

  /**
   * Tente de collecter de l'or automatiquement.
   * 
   * @param amount Montant à ajouter.
   * @return true si fusionné avec une pile existante, false sinon (nécessite une
   *         place).
   */
  public boolean collectGold(int amount) {
    if (amount <= 0)
      return false;

    for (Equipment existing : positions.keySet()) {
      switch (existing.item()) {
        case backpackhero.model.item.Gold g -> {
          replaceGoldStack(existing, g.getAmount() + amount);
          return true;
        }
        default -> {
        }
      }
    }
    return false;
  }

  private boolean addGoldAmount(int amount) {
    if (amount <= 0) {
      return false;
    }

    Equipment goldEq = findGoldEquipment();
    if (goldEq == null) {
      return false; // aucune pile d'or existante
    }

    // On sait que goldEq.item() est un Gold, on refait un switch pour respecter la
    // contrainte
    switch (goldEq.item()) {
      case backpackhero.model.item.Gold existingGold -> {
        int total = existingGold.getAmount() + amount; // ou existingGold.amount()
        replaceGoldStack(goldEq, total);
        return true;
      }
      default -> {
        // théoriquement impossible si findGoldEquipment est correct
        return false;
      }
    }
  }

  private void replaceGoldStack(Equipment existingEq, int newAmount) {
    Position pos = positions.get(existingEq);
    removeEquipment(existingEq);

    var newGold = new backpackhero.model.item.Gold(newAmount);
    var newEq = new Equipment(newGold, existingEq.rotation());

    // On réinsère directement (on sait que la place est libre car on vient de
    // l'enlever)
    placeEquipment(newEq, pos);
    positions.put(newEq, pos);
  }

  private Equipment findGoldEquipment() {
    for (Equipment existing : positions.keySet()) {
      switch (existing.item()) {
        case backpackhero.model.item.Gold _ -> {
          return existing;
        }
        default -> {
          // on continue
        }
      }
    }
    return null;
  }

  public boolean canPlaceEquipment(Equipment equipment, int row, int col) {
    Objects.requireNonNull(equipment, "equipment");
    Shape shape = equipment.getCurrentShape();

    for (Position pos : shape.getOccupiedPositions()) {
      int r = row + pos.row();
      int c = col + pos.col();
      if (!isActiveCell(r, c))
        return false;
      if (grid[r][c] != null) // Occupied check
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
      grid[r][c] = equipment;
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
    for (int r = 0; r < MAX_ROWS; r++) {
      for (int c = 0; c < MAX_COLS; c++) {

        if (grid[r][c] == equipment) {
          grid[r][c] = null;
        }
      }
    }
  }

  /** Retourne la position d'un équipement dans le sac. */
  public Position getPosition(Equipment equipment) {
    return positions.get(equipment);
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

  /**
   * Insère une curse à une position précise (row, col), en écrasant ce qui gêne.
   * 
   * @return true si posé, false si hors bornes.
   */
  public boolean insertCurse(Curse curse, int row, int col) {
    if (curse == null)
      return false;
    var eqCurse = new Equipment(curse, 0);
    // forceAddEquipment checks bounds internally
    return forceAddEquipment(eqCurse, row, col);
  }

  /** Bornes uniquement (ignore l'occupation), sur la zone active. */
  private boolean fitsInsideActive(Equipment equipment, int baseR, int baseC) {
    var shape = equipment.getCurrentShape();
    for (var pos : shape.getOccupiedPositions()) {
      int r = baseR + pos.row();
      int c = baseC + pos.col();
      if (!isActiveCell(r, c))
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
    if (!fitsInsideActive(equipment, row, col)) {
      return false;
    }

    // 2) équipements à retirer (dédupliqués)
    Shape shape = equipment.getCurrentShape();
    List<Equipment> toRemove = new ArrayList<>();
    for (Position pos : shape.getOccupiedPositions()) {
      int r = row + pos.row();
      int c = col + pos.col();
      if (grid[r][c] != null) {
        Equipment existing = grid[r][c];
        if (existing.item() instanceof Curse) {
          return false;
        }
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

  public int getGoldAmount() {
    Equipment goldEq = findGoldEquipment();
    if (goldEq != null && goldEq.item() instanceof backpackhero.model.item.Gold g) {
      return g.getAmount();
    }
    return 0;
  }

  public boolean payGold(int amount) {
    if (amount <= 0)
      return true;
    int current = getGoldAmount();
    if (current < amount)
      return false;

    Equipment goldEq = findGoldEquipment();
    // Should not be null if current >= amount > 0
    if (goldEq != null && goldEq.item() instanceof backpackhero.model.item.Gold) {
      int newAmount = current - amount;
      if (newAmount == 0) {
        removeEquipment(goldEq);
      } else {
        replaceGoldStack(goldEq, newAmount);
      }
      return true;
    }
    return false;
  }

  public List<Equipment> getEquipments() {
    return List.copyOf(positions.keySet());
  }

}
