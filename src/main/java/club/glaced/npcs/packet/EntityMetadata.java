package club.glaced.npcs.packet;

import com.github.retrooper.packetevents.manager.server.ServerVersion;
import com.github.retrooper.packetevents.protocol.entity.data.EntityData;
import com.github.retrooper.packetevents.protocol.entity.data.EntityDataTypes;
import com.github.retrooper.packetevents.protocol.entity.pose.EntityPose;
import com.github.retrooper.packetevents.protocol.item.ItemStack;
import com.github.retrooper.packetevents.util.Vector3f;
import net.kyori.adventure.text.Component;

/**
 * Entity metadata entries. Every protocol index used by the plugin lives here, so a protocol change
 * is fixed in one place.
 */
public final class EntityMetadata {

    public static final byte FLAG_CROUCHING = 0x02;
    public static final byte FLAG_SWIMMING = 0x10;
    public static final byte FLAG_GLOWING = 0x40;

    public static final byte BILLBOARD_CENTER = 3;
    public static final byte TEXT_SHADOW = 0x01;
    public static final byte ITEM_CONTEXT_GUI = 6;

    private static final int FLAGS = 0;
    private static final int POSE = 6;
    private static final int SKIN_LAYERS_LEGACY = 17;
    private static final int SKIN_LAYERS_AVATAR = 16;
    private static final byte ALL_SKIN_LAYERS = 0x7F;

    private static final int DISPLAY_SCALE = 12;
    private static final int DISPLAY_BILLBOARD = 15;
    private static final int DISPLAY_TEXT = 23;
    private static final int DISPLAY_LINE_WIDTH = 24;
    private static final int DISPLAY_BACKGROUND = 25;
    private static final int DISPLAY_TEXT_FLAGS = 27;
    private static final int DISPLAY_ITEM = 23;
    private static final int DISPLAY_ITEM_CONTEXT = 24;

    private static final int TEXT_LINE_WIDTH = 1024;

    private EntityMetadata() {
    }

    public static EntityData<Byte> flags(byte flags) {
        return new EntityData<>(FLAGS, EntityDataTypes.BYTE, flags);
    }

    public static EntityData<EntityPose> pose(EntityPose pose) {
        return new EntityData<>(POSE, EntityDataTypes.ENTITY_POSE, pose);
    }

    /**
     * Shows the outer skin layer (hat, jacket, sleeves, trousers). Its index moved in 1.21.9.
     */
    public static EntityData<Byte> allSkinLayers() {
        int index = Packets.serverAtLeast(ServerVersion.V_1_21_9) ? SKIN_LAYERS_AVATAR : SKIN_LAYERS_LEGACY;
        return new EntityData<>(index, EntityDataTypes.BYTE, ALL_SKIN_LAYERS);
    }

    public static EntityData<Vector3f> displayScale(float scale) {
        return new EntityData<>(DISPLAY_SCALE, EntityDataTypes.VECTOR3F, new Vector3f(scale, scale, scale));
    }

    public static EntityData<Byte> billboard(byte mode) {
        return new EntityData<>(DISPLAY_BILLBOARD, EntityDataTypes.BYTE, mode);
    }

    public static EntityData<Component> text(Component text) {
        return new EntityData<>(DISPLAY_TEXT, EntityDataTypes.ADV_COMPONENT, text);
    }

    public static EntityData<Integer> lineWidth() {
        return new EntityData<>(DISPLAY_LINE_WIDTH, EntityDataTypes.INT, TEXT_LINE_WIDTH);
    }

    public static EntityData<Integer> background(int argb) {
        return new EntityData<>(DISPLAY_BACKGROUND, EntityDataTypes.INT, argb);
    }

    public static EntityData<Byte> textFlags(byte flags) {
        return new EntityData<>(DISPLAY_TEXT_FLAGS, EntityDataTypes.BYTE, flags);
    }

    public static EntityData<ItemStack> item(ItemStack item) {
        return new EntityData<>(DISPLAY_ITEM, EntityDataTypes.ITEMSTACK, item);
    }

    public static EntityData<Byte> itemContext(byte context) {
        return new EntityData<>(DISPLAY_ITEM_CONTEXT, EntityDataTypes.BYTE, context);
    }
}
