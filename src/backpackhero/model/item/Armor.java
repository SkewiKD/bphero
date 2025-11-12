package backpackhero.model.item;

/* Armor.java
 * Armor increasing defence.
 */
public final class Armor implements Item {
 private final int defense;
 
 public Armor(int defense) {
     this.defense = defense;
 }
 
 public boolean isUsable() { return false; }  // Passif
 
 public int getDefense() { return defense; }
}

