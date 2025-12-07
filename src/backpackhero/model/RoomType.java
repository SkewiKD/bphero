package backpackhero.model;

/**
 * Types of rooms in the dungeon.
 */
public enum RoomType {
    /** Passable room with no special event; used for navigation. */
    CORRIDOR,
    /** Contains an enemy that must be defeated to proceed. */
    ENEMY,
    /** Contains free loot that can be collected. */
    TREASURE,
    /** Shop where items can be purchased with gold. */
    MERCHANT,
    /** Provides healing services for a gold cost. */
    HEALER,
    /** Leads to the next dungeon floor. */
    EXIT,
    /** Random event room. */
    SURPRISE,
    /** Blocked passage requiring a key. */
    LOCKED_GATE
}
