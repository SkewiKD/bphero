package backpackhero.model.item;

import backpackhero.model.Shape;

/** Hachette: 4 dmg, ou 1 dmg si une armure est équipée. */
public record Hatchet(int damage, int damageWithArmor) implements Item {
  public Hatchet {
    if (damage <= 0) throw new IllegalArgumentException("damage");
    if (damageWithArmor < 0) throw new IllegalArgumentException("damageWithArmor");
  }
  @Override public boolean isUsable()  { return true; }
  @Override public Shape getShape()    { return new Shape(1, 2, new boolean[][]{{true},{true}}); }
  @Override public int getEnergyCost() { return 1; }
  @Override public int getManaCost()   { return 0; }
  @Override public String getName()    { return "Hatchet"; }
}
