package backpackhero.model;

/**
 * Status effects that can be applied during combat.
 * Effects are temporary and decay by 1 stack per turn.
 */
public enum StatusEffect {
    /** Deals damage at the end of each turn (ignores block). */
    POISON,

    /** Increases damage dealt by weapons. */
    RAGE,

    /** Decreases damage dealt by weapons. */
    WEAK
}
