package backpackhero.model;

import java.util.Random;

/** Centralized random number generator for reproducible gameplay. */
public final class Randoms {
	private static final Random RNG = new Random();

	/**
	 * Sets the seed for reproducible random sequences.
	 * Call at application startup for deterministic runs.
	 *
	 * @param seed the random seed
	 */
	public static void setSeed(long seed) {
		RNG.setSeed(seed);
	}

	/**
	 * Returns a random integer in [0, bound).
	 *
	 * @param bound exclusive upper bound
	 * @return random int, or 0 if bound negative
	 */
	public static int nextInt(int bound) {
		if (bound <= 0)
			return 0;
		return RNG.nextInt(bound);
	}

	/**
	 * Selects an index based on weighted probabilities.
	 *
	 * @param weights non-negative weight for each index
	 * @return selected index
	 */
	public static int pickWeightedIndex(int[] weights) {
		if (weights == null || weights.length == 0)
			throw new IllegalArgumentException("weights must not be null/empty");

		var total = 0;
		for (var w : weights) {
			if (w < 0)
				throw new IllegalArgumentException("weight < 0: " + w);
			total += w;
		}

		if (total == 0)
			throw new IllegalArgumentException("all weights are zero");

		var r = RNG.nextInt(total);
		var acc = 0;

		for (var i = 0; i < weights.length; i++) {
			acc += weights[i];
			if (r < acc)
				return i;
		}

		throw new IllegalStateException("unreachable");
	}

}
