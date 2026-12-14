package club.glaced.npcs.npc.owner.protection;

import org.bukkit.Location;
import org.bukkit.entity.Player;

/**
 * Tells whether a player owns the land at a location, through a region plugin.
 */
public interface RegionHook {

    String name();

    /**
     * @param requireOwner {@code true} when being a member of the region is not enough
     */
    boolean canPlace(Player player, Location location, boolean requireOwner);
}
