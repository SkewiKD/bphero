package backpackhero.model.item;

import java.util.Objects;

import backpackhero.model.Backpack;
import backpackhero.model.Shape;

/**
 * Wraps an Item with mutable rotational state for backpack placement.
 * Position is managed by {@link Backpack}; this class only tracks rotation
 * (0–3 turns).
 */
public final class Equipment {
  private final Item item;
  private final int rotation;

  /**
   * Creates an Equipment wrapping an item with the given rotation.
   *
   * @param item     the item (must not be null)
   * @param rotation current rotation in quarter turns (0–3)
   */
  public Equipment(Item item, int rotation) {
    Objects.requireNonNull(item, "item");
    if (rotation < 0 || rotation > 3) {
      throw new IllegalArgumentException("rotation must be between 0 and 3");
    }
    this.item = item;
    this.rotation = rotation;
  }

  /**
   * Returns the item.
   *
   * @return the item
   */
  public Item item() {
    return item;
  }

  /**
   * Returns the current rotation.
   *
   * @return rotation in quarter turns (0–3)
   */
  public int rotation() {
    return rotation;
  }

  /**
   * Returns the item's shape after applying current rotation.
   *
   * @return rotated Shape
   */
  public Shape getCurrentShape() {
    Shape shape = item.getShape();
    for (int i = 0; i < rotation; i++) {
      shape = shape.rotated();
    }
    return shape;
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
