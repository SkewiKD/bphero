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
 * - rectangular active zone: starts at 3x3, can grow up to 5x7.
 * - occupation via Equipment -> getCurrentShape() (rotation included).
 * - provides applyPassivesTo(Hero) to recalculate passives (e.g. max mana).
 */
public final class Backpack {
  private static final int INITIAL_ROWS = 3;
  private static final int INITIAL_COLS = 3;
  private static final int MAX_ROWS = 5;
  private static final int MAX_COLS = 7;

  /**
   * equipment grid. null if empty.
   */
  private final Equipment[][] grid = new Equipment[MAX_ROWS][MAX_COLS];

  /**
   * activation grid (unlocked cells).
   */
  private final boolean[][] activeCells = new boolean[MAX_ROWS][MAX_COLS];

  /** equipment positions. */
  private final Map<Equipment, Position> positions = new HashMap<>();

  public Backpack() {
    // initialization: 3x3 active zone (0,0 to 2,2)
    for (int r = 0; r < INITIAL_ROWS; r++) {
      for (int c = 0; c < INITIAL_COLS; c++) {
        activeCells[r][c] = true;
      }
    }
  }

  // visibility: public, in Backpack.java

  /** returns the equipment at (r,c), or null if empty. */
  public Equipment equipmentAt(int r, int c) {
    if (r < 0 || c < 0 || r >= MAX_ROWS || c >= MAX_COLS)
      return null;
    return grid[r][c];
  }

  /**
   * is cell (r,c) in the active zone?
   */
  public boolean isActiveCell(int r, int c) {
    // checks if cell (r,c) is in the active zone
    if (r < 0 || c < 0 || r >= MAX_ROWS || c >= MAX_COLS)
      return false;
    return activeCells[r][c];
  }

  /** activates a specific cell (for level up). */
  public void activateCell(int r, int c) {
    if (r >= 0 && c >= 0 && r < MAX_ROWS && c < MAX_COLS) {
      activeCells[r][c] = true;
    }
  }

  /**
   * checks if cell (r,c) is adjacent (up/down/left/right) to at least one active
   * cell.
   * useful to validate expansion.
   */
  public boolean isAdjacentToActive(int r, int c) {
    // checks if cell (r,c) is adjacent to at least one active cell
    if (r < 0 || c < 0 || r >= MAX_ROWS || c >= MAX_COLS)
      return false;

    for (Direction dir : Direction.values()) {
      if (isActiveCell(r + dir.rowOffset(), c + dir.colOffset())) {
        return true;
      }
    }

    return false;
  }

  /** max dimensions (useful for the view). */
  public int maxRows() {
    return MAX_ROWS;
  }

  public int maxCols() {
    return MAX_COLS;
  }

  /** places an equipment at (row,col) if possible. */
  public boolean addEquipment(Equipment equipment, int row, int col) {
    // places an equipment at (row,col) if possible
    Objects.requireNonNull(equipment, "equipment");
    // special case: the equipment is gold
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
   * tries to collect gold automatically.
   * 
   * @param amount amount to add.
   * @return true if merged with existing stack, false otherwise (needs a
   *         place).
   */
  public boolean collectGold(int amount) {
    // tries to collect gold automatically by merging with existing stack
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
    // adds gold to an existing stack if found
    if (amount <= 0) {
      return false;
    }

    Equipment goldEq = findGoldEquipment();
    if (goldEq == null) {
      return false; // no existing gold stack
    }

    // we know goldEq.item() is Gold, we do a switch to respect the
    // constraint
    switch (goldEq.item()) {
      case backpackhero.model.item.Gold existingGold -> {
        int total = existingGold.getAmount() + amount; // or existingGold.amount()
        replaceGoldStack(goldEq, total);
        return true;
      }
      default -> {
        // theoretically impossible if findGoldEquipment is correct
        return false;
      }
    }
  }

  private void replaceGoldStack(Equipment existingEq, int newAmount) {
    Position pos = positions.get(existingEq);
    removeEquipment(existingEq);

    var newGold = new backpackhero.model.item.Gold(newAmount);
    var newEq = new Equipment(newGold, existingEq.rotation());

    // we reinsert directly (we know the place is free because we just
    // removed it)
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
          // we continue
        }
      }
    }
    return null;
  }

  public boolean canPlaceEquipment(Equipment equipment, int row, int col) {
    // checks if an item can be placed at the specified position
    Objects.requireNonNull(equipment, "equipment");
    Shape shape = equipment.getCurrentShape();

    for (Position pos : shape.getOccupiedPositions()) {
      int r = row + pos.row();
      int c = col + pos.col();
      if (!isActiveCell(r, c))
        return false;
      if (grid[r][c] != null) // occupied check
        return false;
    }
    return true;
  }

  /** marks cells occupied by equipment at the given position. */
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

  /** removes an equipment (and frees cells). */
  public void removeEquipment(Equipment equipment) {
    // removes an equipment (and frees cells)
    Objects.requireNonNull(equipment, "equipment");
    clearEquipmentCells(equipment);
    positions.remove(equipment);

  }

  /** frees all cells occupied by an equipment. */
  private void clearEquipmentCells(Equipment equipment) {
    for (int r = 0; r < MAX_ROWS; r++) {
      for (int c = 0; c < MAX_COLS; c++) {

        if (grid[r][c] == equipment) {
          grid[r][c] = null;
        }
      }
    }
  }

  /** returns the position of an equipment in the bag. */
  public Position getPosition(Equipment equipment) {
    return positions.get(equipment);
  }

  /**
   * recomputes passives based on placed items (call after modification).
   */
  public void applyPassivesTo(Hero hero) {
    // recomputes passives based on placed items (call after modification)
    Objects.requireNonNull(hero, "hero");
    int maxMana = positions.keySet().stream()
        .map(Equipment::item)
        .filter(it -> it instanceof ManaStone)
        .mapToInt(it -> ((ManaStone) it).manaProvided())
        .sum();

    hero.setMaxMana(maxMana);
  }

  /**
   * inserts a curse at a specific position (row, col), overwriting obstacles.
   * 
   * @return true if placed, false if out of bounds.
   */
  public boolean insertCurse(Curse curse, int row, int col) {
    if (curse == null)
      return false;
    var eqCurse = new Equipment(curse, 0);
    // forceAddEquipment checks bounds internally
    return forceAddEquipment(eqCurse, row, col);
  }

  /** bounds only (ignores occupation), on the active zone. */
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
   * forced placement at (row,col): checks bounds, removes collisions, then
   * places.
   */
  private boolean forceAddEquipment(Equipment equipment, int row, int col) {
    // forced placement at (row,col): checks bounds, removes collisions, then places
    Objects.requireNonNull(equipment, "equipment");

    // 1) bounds (rotation already fixed in equipment)
    if (!fitsInsideActive(equipment, row, col)) {
      return false;
    }

    // 2) equipment to remove (deduplicated)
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

    // 3) removes conflicts via existing API
    for (Equipment eq : toRemove) {
      removeEquipment(eq);
    }

    // 4) places the equipment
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
    // attempts to pay a gold amount using gold items in the backpack
    if (amount <= 0)
      return true;
    int current = getGoldAmount();
    if (current < amount)
      return false;

    Equipment goldEq = findGoldEquipment();
    // should not be null if current >= amount > 0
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
