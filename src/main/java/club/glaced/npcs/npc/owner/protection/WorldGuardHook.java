package club.glaced.npcs.npc.owner.protection;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldguard.LocalPlayer;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.bukkit.WorldGuardPlugin;
import com.sk89q.worldguard.protection.ApplicableRegionSet;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import org.bukkit.Location;
import org.bukkit.entity.Player;

/**
 * WorldGuard regions. ProtectionStones creates WorldGuard regions too, so it is covered by this hook.
 */
final class WorldGuardHook implements RegionHook {

    private static final String GLOBAL_REGION = "__global__";

    @Override
    public String name() {
        return "WorldGuard";
    }

    @Override
    public boolean canPlace(Player player, Location location, boolean requireOwner) {
        ApplicableRegionSet regions = WorldGuard.getInstance().getPlatform().getRegionContainer()
                .createQuery().getApplicableRegions(BukkitAdapter.adapt(location));
        LocalPlayer local = WorldGuardPlugin.inst().wrapPlayer(player);
        for (ProtectedRegion region : regions) {
            if (GLOBAL_REGION.equals(region.getId())) continue;
            if (requireOwner ? region.isOwner(local) : region.isMember(local)) return true;
        }
        return false;
    }
}
