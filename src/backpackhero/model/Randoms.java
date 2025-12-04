package backpackhero.model;

import java.util.Random;

/** central and seedable RNG. keep it simple. */
public final class Randoms {
	private static final Random RNG = new Random();

	private Randoms() {
	}

	/** for reproducible runs: call it at launch. */
	public static void setSeed(long seed) {
		RNG.setSeed(seed);
	}

	/** [0, bound). returns 0 if bound <= 0. */
	public static int nextInt(int bound) {
		if (bound <= 0)
			return 0;
		return RNG.nextInt(bound);
	}

	public static double nextDouble() {
		return RNG.nextDouble();
	}

	/** draws an index according to weights (negatives = 0). */
	public static int pickWeightedIndex(int[] weights) {
		// selects an index based on weights
		if (weights == null || weights.length == 0)
			throw new IllegalArgumentException("weights must not be null/empty");

		int total = 0;
		for (int w : weights) {
			if (w < 0)
				throw new IllegalArgumentException("weight < 0: " + w);
			total += w;
		}

		if (total == 0)
			throw new IllegalArgumentException("all weights are zero");

		int r = RNG.nextInt(total);
		int acc = 0;

		for (int i = 0; i < weights.length; i++) {
			acc += weights[i];
			if (r < acc)
				return i;
		}

		throw new IllegalStateException("unreachable");
	}

}
