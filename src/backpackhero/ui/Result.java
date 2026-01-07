package backpackhero.ui;

/**
 * Return values for UI loops indicating navigation intent.
 */
public enum Result {
    /** Stay in current screen/loop. */
    CONTINUE,
    /** Exit application. */
    QUIT,
    /** Proceed to the next dungeon floor. */
    NEXT_FLOOR,
    /** Hero has died. */
    HERO_DIED,
    /** Player has won the game. */
    VICTORY,
    /** Show Hall of Fame. */
    HALL_OF_FAME
}
