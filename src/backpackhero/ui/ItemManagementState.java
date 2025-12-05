package backpackhero.ui;

import java.util.ArrayList;
import java.util.List;

import backpackhero.model.item.Equipment;

/**
 * Shared state for item management views (Treasure, Merchant, Inventory).
 * Tracks the currently held item and floating items.
 */
public final class ItemManagementState {
    Equipment heldItem;
    boolean heldItemFromExternal; // true if item comes from shop/treasure (not backpack)
    int originalRow; // original position if item comes from backpack
    int originalCol;
    int paidPrice; // prix payé pour l'item (pour remboursement)

    int pointerX;
    int pointerY;
    final List<FloatingItem> floatingItems = new ArrayList<>();

    public Equipment getHeldItem() {
        return heldItem;
    }

    public void setHeldItem(Equipment item) {
        this.heldItem = item;
    }

    public boolean isHeldItemFromExternal() {
        return heldItemFromExternal;
    }

    public void setHeldItemFromExternal(boolean fromExternal) {
        this.heldItemFromExternal = fromExternal;
    }

    public int getPaidPrice() {
        return paidPrice;
    }

    public void setPaidPrice(int price) {
        this.paidPrice = price;
    }

    public int getOriginalRow() {
        return originalRow;
    }

    public int getOriginalCol() {
        return originalCol;
    }

    public void setOriginalPosition(int row, int col) {
        this.originalRow = row;
        this.originalCol = col;
    }

    public int getPointerX() {
        return pointerX;
    }

    public int getPointerY() {
        return pointerY;
    }

    public void setPointerPosition(int x, int y) {
        this.pointerX = x;
        this.pointerY = y;
    }

    public List<FloatingItem> getFloatingItems() {
        return floatingItems;
    }

    public void clearHeldItem() {
        this.heldItem = null;
        this.paidPrice = 0;
    }
}
