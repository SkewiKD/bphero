package backpackhero.model.item;

import java.util.Objects;

import backpackhero.model.Backpack;
import backpackhero.model.Shape;

/**
 * Wraps an Item with mutable rotational state for backpack placement.
 * Position is managed by {@link Backpack}; this record only tracks rotation
 * (0–3 turns).
 *
 * @param item     the item (must not be null)
 * @param rotation current rotation in quarter turns (0–3)
 */
public record Equipment(Item item, int rotation) {

  public Equipment {
    Objects.requireNonNull(item, "item");
    if (rotation < 0 || rotation > 3) {
      throw new IllegalArgumentException("rotation must be between 0 and 3");
    }
  }

  /**
   * Returns the item's shape after applying current rotation.
   *
   * @return rotated Shape
   */
  public Shape getCurrentShape() {
    return item.getShape().rotated(rotation);
  }

  /**
   * Creates a new Equipment rotated 90° clockwise.
   *
   * @return rotated Equipment
   */
  public Equipment rotate() {
    return new Equipment(item, (rotation + 1) % 4);
  }
}
