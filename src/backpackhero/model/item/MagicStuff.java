package backpackhero.model.item;

/* MagicStuff.java
 * Magic weapon using mana.
 */
public record MagicStuff(int att, int attBonus, int def, int defBonus, int heal, int hpBonus) implements Item {
	
}
