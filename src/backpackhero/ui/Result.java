package backpackhero.ui;

/**
 * Return values for UI loops indicating navigation intent.
 */
enum Result {
    /** Stay in current screen/loop. */
    CONTINUE,
    /** Exit application. */
    QUIT,
    /** Proceed to the next dungeon floor. */
    NEXT_FLOOR
}