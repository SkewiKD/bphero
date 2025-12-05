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

/** item draw for different contexts: shop, treasure, combat. */
public final class LootTable {
  private LootTable() {
  }

  // Record pour les items du shop avec leur prix
  public record ShopItem(Item item, int price) {
  }

  // a loot table entry: the item (immutable) + a weight
  private record LootEntry(Item item, int weight) {
  }

  // shop entry: item + weight + price
  private record ShopEntry(Item item, int weight, int price) {
  }

  // ---------------------------------------------------------------------------
  // Shop items (meilleurs items, avec prix)
  // ---------------------------------------------------------------------------
  private static final List<ShopEntry> SHOP_ENTRIES = List.of(
      new ShopEntry(new Sword("Iron Sword", 10, 1), 3, 15),
      new ShopEntry(new Sword("Steel Sword", 14, 2), 2, 25),
      new ShopEntry(new Shield("Iron Shield", 10, 1), 3, 15),
      new ShopEntry(new Armor("Iron Armor", 5), 2, 20),
      new ShopEntry(new ManaStone(5), 2, 18),
      new ShopEntry(new HealthPotion("Large Potion", 25), 2, 12),
      new ShopEntry(new MagicStuff(10, 0, 0, 0, 0, 0), 2, 30));

  // ---------------------------------------------------------------------------
  // Treasure items (items classiques, gratuits)
  // ---------------------------------------------------------------------------
  private static final List<LootEntry> TREASURE_ENTRIES = List.of(
      new LootEntry(new Sword("Wooden Sword", 6, 1), 3),
      new LootEntry(new Sword("Iron Sword", 10, 1), 2),
      new LootEntry(new Shield("Wooden Shield", 8, 1), 3),
      new LootEntry(new Armor("Leather Armor", 2), 2),
      new LootEntry(new Dart(3), 3),
      new LootEntry(new ManaStone(3), 2),
      new LootEntry(new HealthPotion("Small Potion", 15), 3),
      new LootEntry(new Gold(10), 3));

  // ---------------------------------------------------------------------------
  // Combat drop items (gold, potions, items basiques, gratuits)
  // ---------------------------------------------------------------------------
  private static final List<LootEntry> COMBAT_ENTRIES = List.of(
      new LootEntry(new Gold(5), 5),
      new LootEntry(new Gold(10), 3),
      new LootEntry(new HealthPotion("Small Potion", 5), 3),
      new LootEntry(new Dart(2), 2),
      new LootEntry(new Sword("Wooden Sword", 6, 1), 1),
      new LootEntry(new Shield("Wooden Shield", 8, 1), 1));

  // ---------------------------------------------------------------------------
  // Méthodes de tirage
  // ---------------------------------------------------------------------------

  /** offers 'count' items from SHOP loot table WITH prices. */
  public static List<ShopItem> offerShop(int count) {
    if (count <= 0)
      count = 1;
    List<ShopItem> out = new ArrayList<>(count);
    int[] weights = SHOP_ENTRIES.stream().mapToInt(ShopEntry::weight).toArray();

    for (int i = 0; i < count; i++) {
      int idx = Randoms.pickWeightedIndex(weights);
      ShopEntry entry = SHOP_ENTRIES.get(idx);
      out.add(new ShopItem(entry.item(), entry.price()));
    }
    return out;
  }

  /** offers 'count' items from TREASURE loot table (free). */
  public static List<Item> offerTreasure(int count) {
    return pickFrom(TREASURE_ENTRIES, count);
  }

  /** offers 'count' items from COMBAT loot table (free). */
  public static List<Item> offerCombat(int count) {
    return pickFrom(COMBAT_ENTRIES, count);
  }

  private static List<Item> pickFrom(List<LootEntry> entries, int count) {
    if (count <= 0)
      count = 1;
    List<Item> out = new ArrayList<>(count);
    int[] weights = entries.stream().mapToInt(LootEntry::weight).toArray();

    for (int i = 0; i < count; i++) {
      int idx = Randoms.pickWeightedIndex(weights);
      out.add(entries.get(idx).item());
    }
    return out;
  }
}
