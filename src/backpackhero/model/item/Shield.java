package backpackhero.model.item;

/* Shield.java
 * Shield that can increase protection statistic during a round.
 */
public record Shield(Integer def) implements Item {
	
	/**
	 * Gets the usability in combat of the item.
	 * 
	 * @return True if the item is usable, false otherwise.
	 */
	public boolean isUsable() {
		return true;
	}

}
