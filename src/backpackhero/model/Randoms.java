package backpackhero.model;

import java.util.Random;

/** RNG centrale et seedable. Garder ça simple. */
public final class Randoms {
  private static final Random RNG = new Random(42L);
  private Randoms() {}

  /** Pour des runs reproductibles : appelle-la au lancement. */
  public static void setSeed(long seed) { RNG.setSeed(seed); }

  /** [0, bound). Retourne 0 si bound <= 0. */
  public static int nextInt(int bound) {
    if (bound <= 0) return 0;
    return RNG.nextInt(bound);
  }

  public static boolean nextBoolean() { return RNG.nextBoolean(); }

  /** Tirage d'un index selon des poids (négatifs = 0). */
  public static int pickWeightedIndex(int[] weights) {
	    if (weights == null || weights.length == 0)
	        throw new IllegalArgumentException("weights must not be null/empty");

	    int total = 0;
	    for (int w : weights) {
	        if (w < 0) throw new IllegalArgumentException("weight < 0: " + w);
	        total += w;
	    }

	    if (total == 0)
	        throw new IllegalArgumentException("all weights are zero");

	    int r = RNG.nextInt(total);
	    int acc = 0;

	    for (int i = 0; i < weights.length; i++) {
	        acc += weights[i];
	        if (r < acc) return i;
	    }

	    throw new IllegalStateException("unreachable");
	}

}
