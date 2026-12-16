package club.glaced.npcs.npc;

/**
 * When an NPC swings its arm.
 */
public enum HandMovement {

    OFF,
    ON_INTERACT,
    AUTOMATIC;

    public HandMovement next() {
        return values()[(ordinal() + 1) % values().length];
    }

    public HandMovement previous() {
        return values()[(ordinal() + values().length - 1) % values().length];
    }
}
