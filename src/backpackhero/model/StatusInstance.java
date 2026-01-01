package backpackhero.model;

/**
 * Represents a single instance of a status effect with a specific power and duration.
 * Multiple instances of the same effect can coexist.
 * 
 * @param effect   the type of status effect (e.g., POISON, RAGE)
 * @param power    the intensity of the effect (e.g., damage amount, stat boost)
 * @param duration remaining turns before this instance expires
 */
public record StatusInstance(StatusEffect effect, int power, int duration) {
    
    public StatusInstance {
        if (power < 0) throw new IllegalArgumentException("Power cannot be negative");
        if (duration < 0) throw new IllegalArgumentException("Duration cannot be negative");
    }

    /**
     * Creates a new instance with duration decreased by 1.
     * @return new StatusInstance with duration - 1
     */
    public StatusInstance decay() {
        return new StatusInstance(effect, power, duration - 1);
    }
}
