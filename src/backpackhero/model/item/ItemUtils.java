package backpackhero.model.item;

import java.util.Objects;

import backpackhero.model.Combat;
import backpackhero.model.Hero;

/**
 * Utility class for item-related operations.
 * Provides helper methods to keep Item interface methods under 20 lines.
 */
public final class ItemUtils {
    /**
     * Validates preconditions and pays resource costs for using an item.
     *
     * @param item   the item being used
     * @param combat the combat context
     * @param hero   the hero using the item
     * @return true if validation passed and resources were paid
     */
    public static boolean validateAndPay(Item item, Combat combat, Hero hero) {
        Objects.requireNonNull(item, "item");
        Objects.requireNonNull(combat, "combat");
        Objects.requireNonNull(hero, "hero");

        if (!item.isUsable())
            return false;

        var eCost = item.getEnergyCost();
        var mCost = item.getManaCost();

        if (eCost < 0 || mCost < 0) {
            throw new IllegalStateException("cost < 0 for item " + item.getName());
        }

        if (!hasResources(hero, eCost, mCost))
            return false;
        return payResources(hero, eCost, mCost);
    }

    private static boolean hasResources(Hero hero, int energy, int mana) {
        if (energy > 0 && hero.energy() < energy)
            return false;
        if (mana > 0 && hero.mana() < mana)
            return false;
        return true;
    }

    private static boolean payResources(Hero hero, int energy, int mana) {
        if (energy > 0 && !hero.spendEnergy(energy))
            return false;
        if (mana > 0 && !hero.spendMana(mana))
            return false;
        return true;
    }

    /**
     * Applies adjacency bonuses after an item is successfully used.
     *
     * @param item      the item that was used
     * @param hero      the hero
     * @param equipment the equipment wrapper (may be null)
     * @param success   whether the item execution succeeded
     */
    public static void applyAdjacencyBonuses(Item item, Hero hero, Equipment equipment, boolean success) {
        Objects.requireNonNull(item, "item");
        Objects.requireNonNull(hero, "hero");
        if (!success || equipment == null)
            return;

        var backpack = hero.backpack();
        if (backpack == null)
            return;

        // HeartGem: +1 HP when adjacent weapon is used
        if (item.isWeapon() && backpack.hasAdjacentItemOfType(equipment, HeartGem.class)) {
            hero.heal(1);
        }
    }
}
