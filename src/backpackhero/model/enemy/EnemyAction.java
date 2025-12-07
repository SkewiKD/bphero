package backpackhero.model.enemy;

/**
 * Enumerates the possible actions an enemy can perform during their turn.
 */
public enum EnemyAction {
    /** Deals damage to the hero. */
    ATTACK,
    /** Gains protection (shield). */
    DEFEND,
    /** Attempts to place a curse in the hero's backpack. */
    CURSE
}
