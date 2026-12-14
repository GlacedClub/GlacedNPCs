package club.glaced.npcs;

import org.bukkit.entity.Player;
import org.bukkit.permissions.PermissionAttachmentInfo;

/**
 * Every permission node of the plugin.
 */
public final class Permissions {

    public static final String ADMIN = "glacednpcs.admin";
    public static final String COMMAND_NPC = "glacednpcs.command.npc";
    public static final String COMMAND_HOLOGRAM = "glacednpcs.command.hologram";
    public static final String GENERATOR = "glacednpcs.generator";
    public static final String BYPASS_REGION = "glacednpcs.bypass.region";
    public static final String BYPASS_LIMIT = "glacednpcs.bypass.limit";
    public static final String FEATURE_GLOW = "glacednpcs.feature.glow";
    public static final String FEATURE_CHUNK_LOADER = "glacednpcs.feature.chunkloader";
    public static final String FEATURE_SHOP = "glacednpcs.feature.shop";
    public static final String FEATURE_MIRROR_SKIN = "glacednpcs.feature.mirrorskin";

    private static final String LIMIT_PREFIX = "glacednpcs.limit.";
    private static final String SHOP_SIZE_PREFIX = "glacednpcs.shop.size.";

    private Permissions() {
    }

    /**
     * The highest {@code glacednpcs.limit.<n>} the player has, or {@code fallback} when none.
     */
    public static int limit(Player player, int fallback) {
        return highest(player, LIMIT_PREFIX, fallback);
    }

    /**
     * The highest {@code glacednpcs.shop.size.<n>} the player has, or {@code fallback} when none.
     */
    public static int shopSize(Player player, int fallback) {
        return highest(player, SHOP_SIZE_PREFIX, fallback);
    }

    private static int highest(Player player, String prefix, int fallback) {
        int highest = -1;
        for (PermissionAttachmentInfo info : player.getEffectivePermissions()) {
            if (!info.getValue() || !info.getPermission().startsWith(prefix)) continue;
            try {
                highest = Math.max(highest, Integer.parseInt(info.getPermission().substring(prefix.length())));
            } catch (NumberFormatException ignored) {
                // a malformed node such as glacednpcs.limit.many grants nothing
            }
        }
        return highest < 0 ? fallback : highest;
    }
}
