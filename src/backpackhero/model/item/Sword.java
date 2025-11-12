package backpackhero.model.item;

/* Sword.java
 * Melee weapon, sword.
 */
public record Sword(Integer att) implements Item {
	
	/**
	 * Gets the usability in combat of the item.
	 * 
	 * @return True if the item is usable, false otherwise.
	 */
	public boolean isUsable() {
		return true;
	}

}
