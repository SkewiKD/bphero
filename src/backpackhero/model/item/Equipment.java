package backpackhero.model.item;

import java.util.Objects;

import backpackhero.model.Shape;

/**
 * État d'un item dans le sac : rotation (0..3 quarts de tour).
 * La position est gérée par Backpack.
 */
public record Equipment(Item item, int rotation) {

  public Equipment {
    Objects.requireNonNull(item, "item");
    if (rotation < 0 || rotation > 3) {
      throw new IllegalArgumentException("rotation must be between 0 and 3");
    }
  }

  /** Shape courante après rotation. */
  public Shape getCurrentShape() {
    return item.getShape().rotated(rotation);
  }

  /** Nouvelle instance avec une autre rotation (0..3). */
  public Equipment withRotation(int newRotation) {
    return new Equipment(item, newRotation);
  }

  /** Retourne une nouvelle instance pivotée de 90 degrés. */
  public Equipment rotate() {
    return withRotation((rotation + 1) % 4);
  }
}
