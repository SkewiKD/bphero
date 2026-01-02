package backpackhero.model.item;

import java.util.Objects;

import backpackhero.model.Combat;
import backpackhero.model.Hero;
import backpackhero.model.Shape;

/**
 * Melee weapon with conditional damage based on armor presence.
 * Deals reduced damage if an Armor item is equipped.
 * Shape: 1×2 vertical.
 * Energy Cost: 1.
 *
 * @param damage          normal damage (must be positive)
 * @param damageWithArmor reduced damage when armor is equipped (must be
 *                        non-negative)
 */
public record Hatchet(String name, int damage, int damageWithArmor, int sellPrice) implements Item {
  public Hatchet {
    Objects.requireNonNull(name, "name must not be null");
    if (damage <= 0)
      throw new IllegalArgumentException("damage");
    if (damageWithArmor < 0)
      throw new IllegalArgumentException("damageWithArmor");
    if (sellPrice < 0) {
      throw new IllegalArgumentException("Sell price cannot be negative");
    }
  }

  public Hatchet(String name, int damage, int energyCost) {
    this(name, damage, energyCost, (int) (damage / 2));
  }

  @Override
  public int getSellPrice() {
    return sellPrice;
  }

  @Override
  public boolean isUsable() {
    return true;
  }

  @Override
  public Shape getShape() {
    return new Shape(1, 2, new boolean[][] { { true }, { true } });
  }

  @Override
  public int getEnergyCost() {
    return 1;
  }

  @Override
  public String getName() {
    return "Hatchet";
  }

  @Override
  public String getShortStats() {
    return damageWithArmor + "-" + damage + " dmg";
  }

  @Override
  public boolean execute(Combat combat, Hero hero) {
    var backpack = hero.backpack();
    var armorEquipped = backpack != null &&
        backpack.getEquipments().stream().anyMatch(eq -> eq.item() instanceof Armor);
    var finalDamage = armorEquipped ? damageWithArmor : damage;
    combat.heroDealDamage(finalDamage);
    return true;
  }

  @Override
  public boolean isWeapon() {
    return true;
  }
}
