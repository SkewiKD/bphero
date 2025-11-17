package backpackhero.model;

import java.util.ArrayList;
import java.util.List;

import backpackhero.model.item.Armor;
import backpackhero.model.item.Dart;
import backpackhero.model.item.Gold;
import backpackhero.model.item.Item;
import backpackhero.model.item.MagicStuff;
import backpackhero.model.item.ManaStone;
import backpackhero.model.item.Shield;
import backpackhero.model.item.Sword;

/** Tirage d’items après combat / coffre. */
public final class LootTable {
  private LootTable() {}

  // Indices des entrées de pool
  private static final int IDX_SWORD = 0;
  private static final int IDX_SHIELD = 1;
  private static final int IDX_DART = 2;
  private static final int IDX_MAGIC = 3;
  private static final int IDX_MANASTONE = 4;
  private static final int IDX_ARMOR = 5;
  private static final int IDX_GOLD = 6;

  // Poids de tirage (débutant : pondération simple)
  private static final int[] WEIGHTS = {
    3, // Sword
    3, // Shield
    3, // Dart
    2, // MagicStuff
    2, // ManaStone
    2, // Armor
    4  // Gold
  };

  /** Offre 'count' items tirés au hasard (doublons possibles). */
  public static List<Item> offer(int count) {
    if (count <= 0) count = 1;
    List<Item> out = new ArrayList<>(count);
    for (int i = 0; i < count; i++) {
      out.add(drawOne());
    }
    return out;
  }

  // ----- internes -----

  private static Item drawOne() {
	  int idx = Randoms.pickWeightedIndex(WEIGHTS);
	  return create(idx);
	}


  private static Item create(int idx) {
	  return switch (idx) {
	      case IDX_SWORD     -> new Sword(6);
	      case IDX_SHIELD    -> new Shield(8);
	      case IDX_DART      -> new Dart(3);
	      case IDX_MAGIC     -> new MagicStuff(7, 0, 0, 0, 0, 0);
	      case IDX_MANASTONE -> new ManaStone(3);
	      case IDX_ARMOR     -> new Armor(2);
	      case IDX_GOLD      -> new Gold(5);
	      default -> throw new IllegalArgumentException("Invalid loot idx: " + idx);
	    };
	}

}
