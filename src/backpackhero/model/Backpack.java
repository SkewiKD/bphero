package backpackhero.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import backpackhero.model.item.Equipment;
import backpackhero.model.item.Curse;
import backpackhero.model.item.ManaStone;
import backpackhero.model.item.Armor;
import backpackhero.model.item.Gold;

/**
 * Grid-based inventory container for the hero's equipment.
 * The backpack uses a fixed 5×7 maximum grid with an expandable active zone
 * starting at 3×3. Equipment placement respects item shapes and grid bounds.
 * Supports gold stacking, curse insertion, and passive effect calculations.
 */
public final class Backpack {
  private static final int INITIAL_ROWS = 3;
  private static final int INITIAL_COLS = 3;
  private static final int MAX_ROWS = 5;
  private static final int MAX_COLS = 7;

  /** Equipment storage grid; null cells are empty. */
  private final Equipment[][] grid = new Equipment[MAX_ROWS][MAX_COLS];

  /** checks which cells are unlocked for item placement. */
  private final boolean[][] activeCells = new boolean[MAX_ROWS][MAX_COLS];

  /** Maps equipment to their top-left positions. */
  private final Map<Equipment, Position> positions = new HashMap<>();

  /**
   * Initializes the backpack with a 3x3 active zone centered in the grid.
   */
  public Backpack() {
    var startRow = (MAX_ROWS - INITIAL_ROWS) / 2; // = 1
    var startCol = (MAX_COLS - INITIAL_COLS) / 2; // = 2
    for (var r = startRow; r < startRow + INITIAL_ROWS; r++) {
      for (var c = startCol; c < startCol + INITIAL_COLS; c++) {
        activeCells[r][c] = true;
      }
    }
  }

  /**
   * Returns the equipment at the specified cell, or null if empty.
   *
   * @param r row index
   * @param c column index
   * @return equipment occupying (r,c), or null if empty or out of bounds
   */
  public Equipment equipmentAt(int r, int c) {
    if (r < 0 || c < 0 || r >= MAX_ROWS || c >= MAX_COLS)
      return null;
    return grid[r][c];
  }

  /**
   * Returns the top-left position of the given equipment in the backpack.
   *
   * @param equipment the equipment to find
   * @return the Position of the equipment's top-left cell, or null if not found
   */
  public Position getPositionOf(Equipment equipment) {
    return positions.get(equipment);
  }

  /**
   * Checks whether a cell is within the active (unlocked) zone.
   *
   * @param r row index
   * @param c column index
   * @return {@code true} if the cell is active and within bounds
   */
  public boolean isActiveCell(int r, int c) {
    if (r < 0 || c < 0 || r >= MAX_ROWS || c >= MAX_COLS)
      return false;
    return activeCells[r][c];
  }

  /**
   * Unlocks a cell for item placement (used during level-up).
   *
   * @param r row index
   * @param c column index
   */
  public void activateCell(int r, int c) {
    if (r >= 0 && c >= 0 && r < MAX_ROWS && c < MAX_COLS) {
      activeCells[r][c] = true;
    }
  }

  /**
   * Checks whether a cell is adjacent to at least one active cell.
   * Used to validate expansion choices during level-up.
   *
   * @param r row index
   * @param c column index
   * @return {@code true} if orthogonally adjacent to an active cell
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

  /**
   * Returns the maximum number of rows in the grid.
   *
   * @return MAX_ROWS
   */
  public int maxRows() {
    return MAX_ROWS;
  }

  /**
   * Returns the maximum number of columns in the grid.
   *
   * @return MAX_COLS
   */
  public int maxCols() {
    return MAX_COLS;
  }

  /**
   * Attempts to place equipment at the specified position.
   * Gold items are automatically merged with existing stacks if present.
   *
   * @param equipment item to place (must not be null)
   * @param row       top-left row position
   * @param col       top-left column position
   * @return {@code true} if placement succeeded
   */
  public boolean addEquipment(Equipment equipment, int row, int col) {
    Objects.requireNonNull(equipment, "equipment");
    switch (equipment.item()) {
      case Gold g -> {
        if (addGoldAmount(g.getAmount())) {
          return true;
        }
      }
      default -> {
      }
    }

    var pos = new Position(row, col);
    if (!canPlaceEquipment(equipment, row, col))
      return false;
    placeEquipment(equipment, pos);
    positions.put(equipment, pos);
    return true;
  }

  /**
   * Attempts to merge gold with an existing stack in the backpack.
   *
   * @param amount gold to add
   * @return {@code true} if merged with an existing gold stack
   */
  public boolean collectGold(int amount) {
    if (amount <= 0)
      return false;

    Equipment goldEq = findGoldEquipment();
    if (goldEq != null && goldEq.item() instanceof Gold existingGold) {
      replaceGoldStack(goldEq, existingGold.getAmount() + amount);
      return true;
    }

    var newEq = new Equipment(new Gold(amount), 0);

    var placement = findFirstPlacement(newEq);
    if (placement == null) {
      return false;
    }

    placeEquipment(newEq, placement);
    positions.put(newEq, placement);
    return true;
  }

  private Position findFirstPlacement(Equipment equipment) {
    for (int r = 0; r < MAX_ROWS; r++) {
      for (int c = 0; c < MAX_COLS; c++) {
        if (canPlaceEquipment(equipment, r, c)) {
          return new Position(r, c);
        }
      }
    }
    return null;
  }

  private boolean addGoldAmount(int amount) {
    // adds gold to an existing stack if found
    if (amount <= 0) {
      return false;
    }

    Equipment goldEq = findGoldEquipment();
    if (goldEq == null) {
      return false;
    }

    switch (goldEq.item()) {
      case Gold existingGold -> {
        var total = existingGold.getAmount() + amount;
        replaceGoldStack(goldEq, total);
        return true;
      }
      default -> {
        return false;
      }
    }
  }

  private void replaceGoldStack(Equipment existingEq, int newAmount) {
    var pos = positions.get(existingEq);
    removeEquipment(existingEq);

    var newGold = new Gold(newAmount);
    var newEq = new Equipment(newGold, existingEq.rotation());

    placeEquipment(newEq, pos);
    positions.put(newEq, pos);
  }

  private Equipment findGoldEquipment() {
    for (Equipment existing : positions.keySet()) {
      switch (existing.item()) {
        case Gold _ -> {
          return existing;
        }
        default -> {
        }
      }
    }
    return null;
  }

  /**
   * Checks whether an equipment can be placed at the given position.
   * Validates that all occupied cells are active and empty.
   *
   * @param equipment item to check
   * @param row       top-left row position
   * @param col       top-left column position
   * @return {@code true} if placement is valid
   */
  public boolean canPlaceEquipment(Equipment equipment, int row, int col) {
    Objects.requireNonNull(equipment, "equipment");
    var shape = equipment.getCurrentShape();

    for (Position pos : shape.getOccupiedPositions()) {
      var r = row + pos.row();
      var c = col + pos.col();
      if (!isActiveCell(r, c))
        return false;
      if (grid[r][c] != null)
        return false;
    }
    return true;
  }

  private void placeEquipment(Equipment equipment, Position topLeft) {
    var shape = equipment.getCurrentShape();
    var baseR = topLeft.row();
    var baseC = topLeft.col();
    for (Position pos : shape.getOccupiedPositions()) {
      var r = baseR + pos.row();
      var c = baseC + pos.col();
      grid[r][c] = equipment;
    }
  }

  /**
   * Removes an equipment from the backpack, freeing its cells.
   *
   * @param equipment item to remove (must not be null)
   */
  public void removeEquipment(Equipment equipment) {
    Objects.requireNonNull(equipment, "equipment");
    clearEquipmentCells(equipment);
    positions.remove(equipment);

  }

  private void clearEquipmentCells(Equipment equipment) {
    for (int r = 0; r < MAX_ROWS; r++) {
      for (int c = 0; c < MAX_COLS; c++) {
        if (grid[r][c] == equipment) {
          grid[r][c] = null;
        }
      }
    }
  }

  /**
   * Returns the position of an equipment.
   *
   * @param equipment item to locate
   * @return top-left Position, or null if not found
   */
  public Position getPosition(Equipment equipment) {
    return positions.get(equipment);
  }

  /**
   * Recomputes passives based on placed items.
   *
   * @param hero hero to apply passives to (must not be null)
   */
  public void applyPassivesTo(Hero hero) {
    Objects.requireNonNull(hero, "hero");

    var maxMana = positions.keySet().stream()
        .map(Equipment::item)
        .filter(it -> it instanceof ManaStone)
        .mapToInt(it -> ((ManaStone) it).manaProvided())
        .sum();
    hero.setMaxMana(maxMana);

    var baseProtection = positions.keySet().stream()
        .map(Equipment::item)
        .filter(it -> it instanceof Armor)
        .mapToInt(it -> ((Armor) it).defense())
        .sum();
    hero.setBaseProtection(baseProtection);
  }

  /**
   * Force-inserts a curse at the specified position.
   * Overwrites colliding non-curse items. Fails if a curse would be overwritten
   * or the position is out of bounds.
   *
   * @param curse curse to insert
   * @param row   target row
   * @param col   target column
   * @return {@code true} if the curse was placed
   */
  public boolean insertCurse(Curse curse, int row, int col) {
    if (curse == null)
      return false;
    var eqCurse = new Equipment(curse, 0);
    return forceAddEquipment(eqCurse, row, col);
  }

  private boolean fitsInsideActive(Equipment equipment, int baseR, int baseC) {
    var shape = equipment.getCurrentShape();
    for (var pos : shape.getOccupiedPositions()) {
      var r = baseR + pos.row();
      var c = baseC + pos.col();
      if (!isActiveCell(r, c))
        return false;
    }
    return true;
  }

  private boolean forceAddEquipment(Equipment equipment, int row, int col) {

    Objects.requireNonNull(equipment, "equipment");

    if (!fitsInsideActive(equipment, row, col)) {
      return false;
    }

    var shape = equipment.getCurrentShape();
    var toRemove = new ArrayList<Equipment>();
    for (Position pos : shape.getOccupiedPositions()) {
      var r = row + pos.row();
      var c = col + pos.col();
      if (grid[r][c] != null) {
        var existing = grid[r][c];
        if (existing.item() instanceof Curse) {
          return false;
        }
        if (!toRemove.contains(existing)) {
          toRemove.add(existing);
        }
      }
    }

    for (Equipment eq : toRemove) {
      removeEquipment(eq);
    }

    var pos = new Position(row, col);
    placeEquipment(equipment, pos);
    positions.put(equipment, pos);
    return true;
  }

  /**
   * Returns the total gold amount in the backpack.
   *
   * @return sum of all gold stacks (0 if none)
   */
  public int getGoldAmount() {
    Equipment goldEq = findGoldEquipment();
    if (goldEq != null && goldEq.item() instanceof Gold g) {
      return g.getAmount();
    }
    return 0;
  }

  /**
   * Attempts to pay a gold cost from the backpack.
   *
   * @param amount gold required
   * @return {@code true} if payment succeeded
   */
  public boolean payGold(int amount) {
    if (amount <= 0)
      return true;
    var current = getGoldAmount();
    if (current < amount)
      return false;

    Equipment goldEq = findGoldEquipment();
    if (goldEq != null && goldEq.item() instanceof Gold) {
      var newAmount = current - amount;
      if (newAmount == 0) {
        removeEquipment(goldEq);
      } else {
        replaceGoldStack(goldEq, newAmount);
      }
      return true;
    }
    return false;
  }

  /**
   * Returns a copy of all equipment in the backpack.
   *
   * @return list of equipment
   */
  public List<Equipment> getEquipments() {
    return List.copyOf(positions.keySet());
  }

  /**
   * Checks whether two pieces of equipment share at least one edge.
   * Two items are adjacent if any cell of one is orthogonally next to any cell of
   * the other.
   *
   * @param a first equipment
   * @param b second equipment
   * @return {@code true} if they share an edge
   */
  public boolean isAdjacent(Equipment a, Equipment b) {
    Objects.requireNonNull(a, "a");
    Objects.requireNonNull(b, "b");
    if (a == null || b == null || a == b)
      return false;

    var posA = positions.get(a);
    var posB = positions.get(b);
    if (posA == null || posB == null)
      return false;

    var occupiedA = a.getCurrentShape().getOccupiedPositions();
    var occupiedB = b.getCurrentShape().getOccupiedPositions();

    for (var relA : occupiedA) {
      var cellARow = posA.row() + relA.row();
      var cellACol = posA.col() + relA.col();

      for (var relB : occupiedB) {
        var cellBRow = posB.row() + relB.row();
        var cellBCol = posB.col() + relB.col();

        // Check orthogonal adjacency (not diagonal)
        var rowDiff = Math.abs(cellARow - cellBRow);
        var colDiff = Math.abs(cellACol - cellBCol);

        if ((rowDiff == 1 && colDiff == 0) || (rowDiff == 0 && colDiff == 1)) {
          return true;
        }
      }
    }
    return false;
  }

  /**
   * Checks whether the given equipment is adjacent to any item of the specified
   * type.
   *
   * @param eq   equipment to check
   * @param type the item type class to look for (e.g., HeartGem.class)
   * @return {@code true} if adjacent to at least one item of that type
   */
  public boolean hasAdjacentItemOfType(Equipment eq, Class<?> type) {
    if (eq == null || type == null)
      return false;

    for (var other : positions.keySet()) {
      if (type.isInstance(other.item()) && isAdjacent(eq, other)) {
        return true;
      }
    }
    return false;
  }

}
