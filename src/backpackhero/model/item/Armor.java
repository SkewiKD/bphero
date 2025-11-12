package backpackhero.model.item;

/* Armor.java
 * Armor increasing defence.
 */
public record Armor(int def) implements Item {
	
	/**
	 * Gets the usability in combat of the item.
	 * 
	 * @return True if the item is usable, false otherwise.
	 */
	public boolean isUsable() {
		return true;
	}
}
