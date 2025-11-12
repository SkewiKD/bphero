package backpackhero.model.item;

/* Dart.java
 * Distance weapon.
 */
public record Dart(int att) implements Item {
	
	/**
	 * Gets the usability in combat of the item.
	 * 
	 * @return True if the item is usable, false otherwise.
	 */
	public boolean isUsable() {
		return true;
	}
}
