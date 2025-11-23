package backpackhero.ui;

import java.util.Objects;

import backpackhero.model.Backpack;
import backpackhero.model.Hero;

/**
 * SimpleBackpackData stores the game state for the backpack demo:
 * - the hero (xp, expansion points, etc.)
 * - the backpack (grid, active cells, items).
 *
 * It also contains the game logic triggered by clicks and level-ups.
 */
public final class SimpleBackpackData {
    private final Hero hero;
    private final Backpack backpack;

    // info sur le dernier clic, pour les messages dans le contrôleur
    private boolean lastActivationHappened;
    private int lastActivatedRow;
    private int lastActivatedCol;
    private boolean lastMoveInvalid;

    /**
     * Creates a new SimpleBackpackData from a hero and a backpack.
     *
     * @param hero     the hero model
     * @param backpack the backpack model
     */
    public SimpleBackpackData(Hero hero, Backpack backpack) {
        this.hero = Objects.requireNonNull(hero);
        this.backpack = Objects.requireNonNull(backpack);
    }

    /**
     * @return the hero model
     */
    public Hero hero() {
        return hero;
    }

    /**
     * @return the backpack model
     */
    public Backpack backpack() {
        return backpack;
    }

    /**
     * Applies the game logic when the user clicks on the cell (row, col).
     * This may consume one expansion point and activate the cell if the move
     * is valid.
     *
     * The result of the move can be queried afterwards with
     * lastActivationHappened(), lastActivatedRow(), lastActivatedCol()
     * and lastMoveInvalid().
     *
     * @param row the row index of the clicked cell
     * @param col the column index of the clicked cell
     */
    public void clickOnCell(int row, int col) {
        lastActivationHappened = false;
        lastMoveInvalid = false;

        if (!backpack.isActiveCell(row, col)
                && backpack.isAdjacentToActive(row, col)
                && hero.getExpansionPoints() > 0) {

            if (hero.spendExpansionPoint()) {
                backpack.activateCell(row, col);
                lastActivationHappened = true;
                lastActivatedRow = row;
                lastActivatedCol = col;
            }
        } else if (hero.getExpansionPoints() > 0
                && !backpack.isActiveCell(row, col)
                && !backpack.isAdjacentToActive(row, col)) {
            // On signale juste que le mouvement était invalide
            lastMoveInvalid = true;
        }
    }

    /**
     * Simulates a level up by giving experience to the hero.
     * (you can adapt the value as you like).
     */
    public void simulateLevelUp() {
        hero.addExperience(10);
    }

    /**
     * @return true if the last click activated a cell.
     */
    public boolean lastActivationHappened() {
        return lastActivationHappened;
    }

    /**
     * @return the row of the last activated cell (only valid if
     *         lastActivationHappened() is true).
     */
    public int lastActivatedRow() {
        return lastActivatedRow;
    }

    /**
     * @return the column of the last activated cell (only valid if
     *         lastActivationHappened() is true).
     */
    public int lastActivatedCol() {
        return lastActivatedCol;
    }

    /**
     * @return true if the last move was invalid (click on a non-adjacent inactive
     *         cell while having points).
     */
    public boolean lastMoveInvalid() {
        return lastMoveInvalid;
    }
}
