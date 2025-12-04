package backpackhero.model.item;

import java.util.Objects;

import backpackhero.model.Combat;
import backpackhero.model.Hero;
import backpackhero.model.Shape;

/**
 * Sealed interface for all backpack items.
 * Items are immutable data definitions (stats, shape).
 * Rotation/position state is managed by Equipment wrapper.
 */
public sealed interface Item
    permits Sword, Shield, Dart, MagicStuff, ManaStone, Armor, Gold, Curse, Hatchet, HealthPotion {

  boolean isUsable();

  Shape getShape();

  int getEnergyCost();

  int getManaCost();

  String getName();

  /**
   * indicates if the item can be rotated.
   * default true, except for curses.
   */
  default boolean canRotate() {
    return true;
  }

  /**
   * default usage of an item.
   * - determines effect by concrete type (pattern switch JDK 25)
   * - checks and pays costs (energy/mana) via Hero
   * - applies effect: damage via Combat.heroDealDamage(...), block via
   * Hero.addProtection(...)
   * returns true if an effect was applied.
   */
  default boolean use(Combat combat, Hero hero) {
    Objects.requireNonNull(combat, "combat");
    Objects.requireNonNull(hero, "hero");

    if (!isUsable())
      return false;

    int damage = 0;
    int block = 0;

    // active effect by type (exhaustive thanks to `sealed`)
    switch (this) {
      case Sword s -> damage = s.damage();
      case Shield sh -> block = sh.defense();
      case Dart d -> damage = d.damage();
      case MagicStuff ms -> damage = ms.att();
      case Hatchet h -> {
        boolean armorEquipped = hero.backpack() != null &&
            hero.backpack().getEquipments().stream().anyMatch(eq -> eq.item() instanceof Armor);
        damage = armorEquipped ? h.damageWithArmor() : h.damage();
      }
      case HealthPotion hp -> {
        hero.heal(hp.healAmount());
        return true; // consumed
      }
      case ManaStone _,Armor _,Gold _,Curse _ -> {
        return false;
      }
    }

    int eCost = getEnergyCost();
    int mCost = getManaCost();

    if (eCost < 0)
      throw new IllegalStateException("energy cost < 0 for item " + getName());
    if (mCost < 0)
      throw new IllegalStateException("mana cost < 0 for item " + getName());

    // sufficient resources?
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
    if (damage > 0)
      combat.heroDealDamage(damage); // awards xp if kill
    if (block > 0)
      hero.addProtection(block);

    return (damage > 0) || (block > 0);
  }
}
