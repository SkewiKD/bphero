package backpackhero.ui.inventory;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import backpackhero.model.item.Equipment;

/**
 * Shared state for item drag-and-drop operations across views.
 * Tracks the currently held item, its origin (backpack or external source),
 * pointer position, and any floating items awaiting placement.
 * Used by {@link TreasureView}, {@link MerchantView}, and
 * {@link InventoryView}.
 */
public final class ItemManagementState {
    /** The item currently being dragged, or null if none. */
    private Equipment heldItem;
    /**
     * True if the held item comes from an external source (shop, treasure) rather
     * than backpack.
     */
    private boolean heldItemFromExternal;
    /** Current pointer X coordinate. */
    private int pointerX;
    /** Current pointer Y coordinate. */
    private int pointerY;
    /** Grab offset: row within item shape where grab occurred. */
    private int grabOffsetRow;
    /** Grab offset: column within item shape where grab occurred. */
    private int grabOffsetCol;
    /** Items that cannot fit in the backpack yet (awaiting placement). */
    private final List<FloatingItem> floatingItems = new ArrayList<>();
    /** True if the shop is in sell mode. */
    private boolean sellMode = false;

    /**
     * Checks if the shop is in sell mode.
     *
     * @return true if selling is active
     */
    public boolean isSellMode() {
        return sellMode;
    }

    /**
     * Toggles the sell mode state.
     */
    public void toggleSellMode() {
        sellMode = !sellMode;
    }

    /**
     * Returns the currently held item.
     *
     * @return held Equipment, or null if none
     */
    public Equipment getHeldItem() {
        return heldItem;
    }

    /**
     * Sets the held item.
     *
     * @param item Equipment to hold
     */
    public void setHeldItem(Equipment item) {
        Objects.requireNonNull(item, "item");
        this.heldItem = item;
    }

    /**
     * Checks whether the held item originated from an external source.
     *
     * @return {@code true} if from shop/treasure, {@code false} if from backpack
     */
    public boolean isHeldItemFromExternal() {
        return heldItemFromExternal;
    }

    /**
     * Sets the external origin flag.
     *
     * @param fromExternal true if item is from external source
     */
    public void setHeldItemFromExternal(boolean fromExternal) {
        heldItemFromExternal = fromExternal;
    }

    /**
     * Returns current pointer X coordinate.
     *
     * @return x position
     */
    public int getPointerX() {
        return pointerX;
    }

    /**
     * Returns current pointer Y coordinate.
     *
     * @return y position
     */
    public int getPointerY() {
        return pointerY;
    }

    /**
     * Updates pointer position.
     *
     * @param x new x coordinate
     * @param y new y coordinate
     */
    public void setPointerPosition(int x, int y) {
        pointerX = x;
        pointerY = y;
    }

    /**
     * Returns the list of floating items.
     *
     * @return mutable list of FloatingItems
     */
    public List<FloatingItem> getFloatingItems() {
        return floatingItems;
    }

    /**
     * Returns the grab offset row.
     *
     * @return row offset within item shape
     */
    public int getGrabOffsetRow() {
        return grabOffsetRow;
    }

    /**
     * Returns the grab offset column.
     *
     * @return column offset within item shape
     */
    public int getGrabOffsetCol() {
        return grabOffsetCol;
    }

    /**
     * Sets the grab offset.
     *
     * @param row row offset within item shape
     * @param col column offset within item shape
     */
    public void setGrabOffset(int row, int col) {
        grabOffsetRow = row;
        grabOffsetCol = col;
    }

    /**
     * Clears the held item and resets grab offset.
     */
    public void clearHeldItem() {
        heldItem = null;
        grabOffsetRow = 0;
        grabOffsetCol = 0;
    }
}
