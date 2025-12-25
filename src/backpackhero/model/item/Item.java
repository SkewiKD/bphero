package backpackhero.model.item;

import java.util.Objects;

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
    permits Sword, Shield, Dart, MagicStuff, ManaStone, Armor, Gold, Curse, Hatchet, HealthPotion {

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
   *
   * @return mana required (0 for non-magical items)
   */
  int getManaCost();

  /**
   * Returns the display name of this item.
   *
   * @return item name
   */
  String getName();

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
   * Checks resource costs, pays them, and applies damage or block.
   *
   * @param combat the current combat context (must not be null)
   * @param hero   the hero using the item (must not be null)
   * @return {@code true} if the item had an effect
   */
  default boolean use(Combat combat, Hero hero) {
    Objects.requireNonNull(combat, "combat");
    Objects.requireNonNull(hero, "hero");

    if (!isUsable())
      return false;

    var eCost = getEnergyCost();
    var mCost = getManaCost();

    if (eCost < 0)
      throw new IllegalStateException("energy cost < 0 for item " + getName());
    if (mCost < 0)
      throw new IllegalStateException("mana cost < 0 for item " + getName());

    // sufficient resources ?
    if (eCost > 0 && hero.energy() < eCost)
      return false;
    if (mCost > 0 && hero.mana() < mCost)
      return false;

    // payment (preconditions on negatives already handled in Hero)
    if (eCost > 0 && !hero.spendEnergy(eCost))
      return false;
    if (mCost > 0 && !hero.spendMana(mCost))
      return false;

    // application
    return execute(combat, hero);
  }
}
