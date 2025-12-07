package backpackhero.model;

import java.util.ArrayList;
import java.util.List;

import backpackhero.model.item.Armor;
import backpackhero.model.item.Dart;
import backpackhero.model.item.Gold;
import backpackhero.model.item.HealthPotion;
import backpackhero.model.item.Item;
import backpackhero.model.item.ManaStone;
import backpackhero.model.item.Shield;
import backpackhero.model.item.Sword;
import backpackhero.model.item.Hatchet;

/**
 * Weighted random item generator for different game contexts.
 * Provides separate loot tables for shop (with prices), treasure (free),
 * and combat drops (free). Each context has its own item pool and weights.
 * Items are immutable, new instances are created on each draw.
 */
public final class LootTable {

  /**
   * Represents a purchasable item with its drop weight and gold price.
   * Used exclusively for merchant shop inventory generation.
   *
   * @param item   the item template
   * @param weight probability weight for random selection
   * @param price  gold cost to purchase
   */
  public record ShopItem(Item item, int weight, int price) {
  }

  /**
   * Represents a free loot item with its drop weight.
   * Used for treasure room and combat drop generation.
   *
   * @param item   the item template
   * @param weight probability weight for random selection
   */
  private record LootEntry(Item item, int weight) {
  }

  // ---------------------------------------------------------------------------
  // Shop items (meilleurs items, avec prix)
  // ---------------------------------------------------------------------------
  private static final List<ShopItem> SHOP_ENTRIES = List.of(
      new ShopItem(new Sword("Iron Sword", 3, 1), 3, 15),
      new ShopItem(new Sword("Gold Sword", 14, 2), 1, 25),
      new ShopItem(new Shield("Iron Shield", 8, 1), 3, 15),
      new ShopItem(new Armor("Iron Armor", 5), 2, 20),
      new ShopItem(new ManaStone(3), 2, 18),
      new ShopItem(new HealthPotion("Large Potion", 25), 2, 12),
      new ShopItem(new Hatchet(4, 1), 3, 10));

  // ---------------------------------------------------------------------------
  // Treasure items (items classiques, gratuits)
  // ---------------------------------------------------------------------------
  private static final List<LootEntry> TREASURE_ENTRIES = List.of(
      new LootEntry(new Sword("Wooden Sword", 6, 1), 3),
      new LootEntry(new Sword("Iron Sword", 10, 1), 2),
      new LootEntry(new Shield("Wooden Shield", 6, 1), 3),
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
      new LootEntry(new Sword("Wooden Sword", 6, 1), 3),
      new LootEntry(new Shield("Wooden Shield", 8, 1), 3));

  // ---------------------------------------------------------------------------
  // Methods for item selection
  // ---------------------------------------------------------------------------

  /**
   * Draws random items from the shop loot table WITH prices.
   * Returns ShopItem list containing both the item and its price.
   *
   * @param count number of items to offer (minimum 1)
   * @return list of randomly selected ShopItems with prices
   */
  public static List<ShopItem> offerShop(int count) {
    if (count <= 0)
      count = 1;
    List<ShopItem> out = new ArrayList<>(count);
    int[] weights = SHOP_ENTRIES.stream().mapToInt(ShopItem::weight).toArray();

    for (int i = 0; i < count; i++) {
      int idx = Randoms.pickWeightedIndex(weights);
      out.add(SHOP_ENTRIES.get(idx));
    }
    return out;
  }

  /**
   * Draws random items from the treasure loot table (free).
   * Returns Item instances directly without pricing.
   *
   * @param count number of items to offer
   * @return list of randomly selected items
   */
  public static List<Item> offerTreasure(int count) {
    return pickFrom(TREASURE_ENTRIES, count);
  }

  /**
   * Draws random items from the combat drop loot table (free).
   * Called after defeating an enemy to generate rewards.
   *
   * @param count number of items to offer (minimum 1)
   * @return list of randomly selected items
   */
  public static List<Item> offerCombat(int count) {
    return pickFrom(COMBAT_ENTRIES, count);
  }

  /**
   * Helper method to draw random items from a loot table.
   * 
   * @param entries list of LootEntry records
   * @param count   number of items to draw
   * @return list of randomly selected items
   */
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
