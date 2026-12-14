package club.glaced.npcs.npc;

import com.github.retrooper.packetevents.protocol.entity.pose.EntityPose;

/**
 * How an NPC stands. {@code nameHeight} is where its name plate starts, in blocks above its feet.
 */
public enum NpcPose {

    STANDING(EntityPose.STANDING, 2.0),
    CROUCHING(EntityPose.CROUCHING, 1.7),
    SITTING(EntityPose.STANDING, 1.45),
    SWIMMING(EntityPose.SWIMMING, 0.75),
    SLEEPING(EntityPose.SLEEPING, 0.5);

    private final EntityPose entityPose;
    private final double nameHeight;

    NpcPose(EntityPose entityPose, double nameHeight) {
        this.entityPose = entityPose;
        this.nameHeight = nameHeight;
    }

    public EntityPose entityPose() {
        return entityPose;
    }

    public double nameHeight() {
        return nameHeight;
    }

    /**
     * Whether the NPC can turn its head toward players in this pose.
     */
    public boolean canLook() {
        return this == STANDING || this == CROUCHING || this == SITTING;
    }

    public NpcPose next() {
        return values()[(ordinal() + 1) % values().length];
    }

    public NpcPose previous() {
        return values()[(ordinal() + values().length - 1) % values().length];
    }
}
