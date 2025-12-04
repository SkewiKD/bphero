package backpackhero.model;

import java.util.ArrayList;
import java.util.List;

import backpackhero.model.item.Armor;
import backpackhero.model.item.Dart;
import backpackhero.model.item.Gold;
import backpackhero.model.item.HealthPotion;
import backpackhero.model.item.Item;
import backpackhero.model.item.MagicStuff;
import backpackhero.model.item.ManaStone;
import backpackhero.model.item.Shield;
import backpackhero.model.item.Sword;

/** item draw after combat / chest. */
public final class LootTable {
  private LootTable() {
  }

  // a loot table entry: the item (immutable) + a weight
  private record LootEntry(Item item, int weight) {
  }

  // the list of possible items with their weights
  private static final List<LootEntry> ENTRIES = List.of(
      new LootEntry(new Sword("Wooden Sword", 6, 1), 3),
      new LootEntry(new Sword("Iron Sword", 10, 1), 2),
      new LootEntry(new Shield("Wooden Shield", 8, 1), 3),
      new LootEntry(new Armor("Leather Armor", 2), 2),
      new LootEntry(new Armor("Iron Armor", 5), 1),
      new LootEntry(new Dart(3), 3),
      new LootEntry(new MagicStuff(7, 0, 0, 0, 0, 0), 2),
      new LootEntry(new ManaStone(3), 2),
      new LootEntry(new HealthPotion("Small Potion", 15), 3),
      new LootEntry(new Gold(5), 4));

  /** offers 'count' items drawn randomly (duplicates possible). */
  public static List<Item> offer(int count) {
    // returns a list of random items
    if (count <= 0)
      count = 1;
    List<Item> out = new ArrayList<>(count);

    // we prepare the weight array for Randoms.pickWeightedIndex
    int[] weights = ENTRIES.stream().mapToInt(LootEntry::weight).toArray();

    for (int i = 0; i < count; i++) {
      int idx = Randoms.pickWeightedIndex(weights);
      // items are records (immutable), we can share the same instance
      out.add(ENTRIES.get(idx).item());
    }
    return out;
  }
}
