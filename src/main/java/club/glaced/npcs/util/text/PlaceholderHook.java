package club.glaced.npcs.util.text;

import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

/**
 * Resolves PlaceholderAPI placeholders when the plugin is installed.
 */
public final class PlaceholderHook {

    private static boolean enabled;

    private PlaceholderHook() {
    }

    public static void detect() {
        enabled = Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI");
    }

    public static String apply(Player player, String text) {
        if (!enabled || player == null || text.indexOf('%') < 0) return text;
        return PlaceholderAPI.setPlaceholders(player, text);
    }

    public static boolean isDynamic(String text) {
        return enabled && text.indexOf('%') >= 0;
    }
}
