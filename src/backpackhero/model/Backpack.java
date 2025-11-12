package backpackhero.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import backpackhero.model.item.Equipment;
import backpackhero.model.item.Item;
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

  /** Grille totale (MAX_ROWS x MAX_COLS), dont on n’active qu’un sous-rectangle rows x cols. */
  private final BackPackCell[][] grid = new BackPackCell[MAX_ROWS][MAX_COLS];

  /** Hauteur/largeur ACTIVES (zone jouable). */
  private int rows = INITIAL_ROWS;
  private int cols = INITIAL_COLS;

  /** Équipements posés. */
  private final List<Equipment> equipments = new ArrayList<>();

  public Backpack() {
    for (int r = 0; r < MAX_ROWS; r++) {
      for (int c = 0; c < MAX_COLS; c++) {
        grid[r][c] = new BackPackCell();
      }
    }
  }

  /** Place un équipement à (row,col) si possible. */
  public boolean addEquipment(Equipment equipment, int row, int col) {
	  Objects.requireNonNull(equipment, "equipment");
	  Equipment placed = equipment.withPosition(row, col);
	  if (!canPlaceEquipment(placed, row, col)) return false;
	  placeEquipment(placed);
	  equipments.add(placed);
	  return true;
	}

	public boolean canPlaceEquipment(Equipment equipment, int row, int col) {
	  Objects.requireNonNull(equipment, "equipment");
	  Shape shape = equipment.getCurrentShape();
	  for (Position pos : shape.getOccupiedPositions()) {
	    int r = row + pos.row();
	    int c = col + pos.col();
	    if (!insideActive(r, c)) return false;
	    if (grid[r][c].isOccupied()) return false;
	  }
	  return true;
	}
  /** Marque les cases occupées par "equipment" déjà positionné. */
  private void placeEquipment(Equipment equipment) {
    Shape shape = equipment.getCurrentShape();
    int baseR = equipment.topLeft().row();
    int baseC = equipment.topLeft().col();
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
	  equipments.remove(equipment);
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

  /**
   * Agrandit la zone ACTIVE en ajoutant jusqu’à additionalCells nouvelles cases.
   * Stratégie simple (débutant) :
   *  - d’abord on étend les colonnes jusqu’à MAX_COLS,
   *  - puis on étend les lignes jusqu’à MAX_ROWS.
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
  /** Recompute des passifs en fonction des items posés (à appeler après modif). */
  public void applyPassivesTo(Hero hero) {
	  Objects.requireNonNull(hero, "hero");
	  int maxMana = 0;
	  for (Equipment eq : equipments) {
	    Item it = eq.item();
	    if (it instanceof ManaStone ms) {
	      maxMana += Math.max(0, ms.manaProvided());
	    }
	  }
	  hero.setMaxMana(maxMana);
	}

  // Helpers
  private boolean insideActive(int r, int c) {
    return r >= 0 && c >= 0 && r < rows && c < cols;
  }

  // Getters
  public int getRows() { return rows; }
  public int getCols() { return cols; }
  public List<Equipment> getEquipments() { return List.copyOf(equipments); }
}
