package backpackhero.model.item;

import backpackhero.model.Combat;
import backpackhero.model.Hero;
import backpackhero.model.Shape;

/**
 * Sealed interface for all backpack items.
 * Items are immutable data definitions containing stats, shape, and usage
 * costs.
 * Rotation and position state is managed externally by {@link Equipment}.
 * The sealed hierarchy enables exhaustive pattern matching in switch
 * expressions.
 *
 */
public sealed interface Item
    permits Sword, Shield, Dart, MagicWeapon, ManaStone, Armor, Gold, Curse, Hatchet, HealthPotion, HeartGem,
    PoisonDagger, RagePotion, Key {

  /**
   * Indicates whether this item can be actively used during combat.
   *
   * @return {@code true} for usable items (weapons, potions), {@code false} for
   *         passives
   */
  boolean isUsable();

  /**
   * Returns the geometric shape of this item for backpack placement.
   *
   * @return the item's Shape
   */
  Shape getShape();

  /**
   * Returns the energy cost to use this item.
   *
   * @return energy required (0 for free or passive items)
   */
  int getEnergyCost();

  /**
   * Returns the mana cost to use this item.
   * Override in items that require mana.
   *
   * @return mana required (0 by default for non-magical items)
   */
  default int getManaCost() {
    return 0;
  }

  /**
   * Returns the display name of this item.
   *
   * @return item name
   */
  String getName();

  /**
   * Indicates whether this item is a key.
   *
   * @return {@code true} for keys, {@code false} otherwise
   */
  default boolean isKey() {
    return false;
  }

  /**
   * Indicates whether this item is a curse.
   *
   * @return {@code true} for curses, {@code false} otherwise
   */
  default boolean isCurse() {
    return false;
  }

  /**
   * Indicates whether the item can be rotated in the inventory.
   *
   * @return {@code true} by default, {@code false} for curses
   */
  default boolean canRotate() {
    return true;
  }

  /**
   * Indicates whether the item should be removed from the backpack after being
   * used successfully.
   *
   * @return {@code true} for consumables (potions), {@code false} by default
   */
  default boolean shouldConsumeAfterUse() {
    return false;
  }

  /**
   * Returns a short string describing the item's key stats.
   * Used for inline display on the backpack grid.
   *
   * @return short stats string (e.g., "6 dmg", "5 def", "+10 HP")
   */
  default String getShortStats() {
    return "";
  }

  /**
   * Returns the sell price of this item at the merchant.
   * Items with sell price 0 cannot be sold.
   *
   * @return gold received when selling (0 = not sellable)
   */
  default int getSellPrice() {
    return 0;
  }

  /**
   * Executes the item's effect during combat.
   * Checks resource costs, pays them, and applies damage or block.
   *
   * @param combat the current combat context (must not be null)
   * @param hero   the hero using the item (must not be null)
   * @return {@code true} if the item had an effect
   */
  boolean execute(Combat combat, Hero hero);

  /**
   * Executes the item's effect during combat.
   * Validates costs, pays them, executes effect, and applies adjacency bonuses.
   *
   * @param combat    the current combat context (must not be null)
   * @param hero      the hero using the item (must not be null)
   * @param equipment the equipment wrapper for adjacency checks (may be null)
   * @return {@code true} if the item had an effect
   */
  default boolean use(Combat combat, Hero hero, Equipment equipment) {
    if (!ItemUtils.validateAndPay(this, combat, hero)) {
      return false;
    }
    var result = execute(combat, hero);
    ItemUtils.applyAdjacencyBonuses(this, hero, equipment, result);
    return result;
  }

  /**
   * Indicates whether this item is classified as a weapon.
   * Weapons benefit from HeartGem adjacency bonus.
   * Override this method in weapon classes to return true.
   *
   * @return {@code true} if this is a weapon, {@code false} otherwise
   */
  default boolean isWeapon() {
    return false;
  }
}
