package backpackhero.model.item;
/* Item.java
 * Interface commune à tous les objets (armes, armures, potions, or...).
 */
public sealed interface Item permits Armor, Dart, Gold, MagicWand, ManaStone, Shield, Sword {

}
