package backpackhero.model.item;

import java.util.Objects;

import backpackhero.model.Position;
import backpackhero.model.Shape;

/**
 * État d’un item posé dans le sac : position + rotation (0..3 quarts de tour).
 */
public record Equipment(Item item, Position topLeft, int rotation) {

  public Equipment {
    Objects.requireNonNull(item, "item");
    Objects.requireNonNull(topLeft, "topLeft");
    if (rotation < 0 || rotation > 3) {
      throw new IllegalArgumentException("rotation must be between 0 and 3");
    }
  }

  /** Shape courante après rotation. */
  public Shape getCurrentShape() {
    return item.getShape().rotated(rotation);
  }

  /** Nouvelle instance avec une autre position. */
  public Equipment withPosition(int row, int col) {
    return new Equipment(item, new Position(row, col), rotation);
  }

  /** Nouvelle instance avec une autre rotation (0..3). */
  public Equipment withRotation(int newRotation) {
    return new Equipment(item, topLeft, newRotation);
  }
}
