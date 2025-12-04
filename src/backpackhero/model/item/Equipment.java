package backpackhero.model.item;

import java.util.Objects;

import backpackhero.model.Shape;

/**
 * item state in backpack: rotation (0..3 quarter turns).
 * position is managed by Backpack.
 */
public record Equipment(Item item, int rotation) {

  public Equipment {
    Objects.requireNonNull(item, "item");
    if (rotation < 0 || rotation > 3) {
      throw new IllegalArgumentException("rotation must be between 0 and 3");
    }
  }

  /** current shape after rotation. */
  public Shape getCurrentShape() {
    return item.getShape().rotated(rotation);
  }

  /** new instance with another rotation (0..3). */
  public Equipment withRotation(int newRotation) {
    return new Equipment(item, newRotation);
  }

  /** returns a new instance rotated by 90 degrees. */
  public Equipment rotate() {
    return withRotation((rotation + 1) % 4);
  }
}
