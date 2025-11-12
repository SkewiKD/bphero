package backpackhero.model.item;

/* MagicStuff.java
 * Magic weapon using mana.
 */
public record MagicStuff(int att, int attBonus, int def, int defBonus, int heal, int hpBonus) implements Item {
	
	/**
	 * Gets the usability in combat of the item.
	 * 
	 * @return True if the item is usable, false otherwise.
	 */
	public boolean isUsable() {
		return true;
	}
}
