package backpackhero.model.item;

/* Item.java
 * Shared Interface for every backpack's item.
 */
public sealed interface Item permits Armor, Dart, Gold, MagicStuff, ManaStone, Shield, Sword, Curse {

}
