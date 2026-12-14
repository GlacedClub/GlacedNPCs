package club.glaced.npcs.npc.owner.protection;

import org.bukkit.Bukkit;

import java.util.Optional;

/**
 * Finds the region plugin installed on the server.
 */
public final class RegionHooks {

    private RegionHooks() {
    }

    public static Optional<RegionHook> detect() {
        if (Bukkit.getPluginManager().isPluginEnabled("WorldGuard")) return Optional.of(new WorldGuardHook());
        return Optional.empty();
    }
}
