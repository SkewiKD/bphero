package backpackhero.model.item;

/* Curse.java
 * Curse given by enemies that takes backpack space and decrease player's statistics.
 */
public record Curse(int attMalus, int defMalus) implements Item {

}
