package club.glaced.npcs.npc.owner;

import club.glaced.npcs.config.Settings;
import club.glaced.npcs.npc.Npc;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.plugin.Plugin;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Keeps the chunks around NPCs with the chunk loader turned on loaded, through plugin chunk tickets.
 */
public final class ChunkLoaderService {

    private final Plugin plugin;
    private final Map<String, Ticket> tickets = new HashMap<>();
    private Settings.ChunkLoader settings;

    public ChunkLoaderService(Plugin plugin, Settings.ChunkLoader settings) {
        this.plugin = plugin;
        this.settings = settings;
    }

    public void reload(Settings.ChunkLoader updated) {
        this.settings = updated;
    }

    public Settings.ChunkLoader settings() {
        return settings;
    }

    /**
     * Loads the chunks this NPC needs now, releasing the ones it held before.
     */
    public void apply(Npc npc) {
        release(npc);
        if (!settings.enabled() || !npc.chunkLoader()) return;
        World world = Bukkit.getWorld(npc.position().world());
        if (world == null) return;

        Set<Long> chunks = new HashSet<>();
        int radius = settings.radius();
        for (int x = npc.position().chunkX() - radius; x <= npc.position().chunkX() + radius; x++) {
            for (int z = npc.position().chunkZ() - radius; z <= npc.position().chunkZ() + radius; z++) {
                world.addPluginChunkTicket(x, z, plugin);
                chunks.add(key(x, z));
            }
        }
        tickets.put(npc.id(), new Ticket(world, chunks));
    }

    public void release(Npc npc) {
        Ticket ticket = tickets.remove(npc.id());
        if (ticket == null) return;
        for (long chunk : ticket.chunks()) {
            if (!stillNeeded(ticket.world(), chunk)) ticket.world().removePluginChunkTicket(x(chunk), z(chunk), plugin);
        }
    }

    public void releaseAll() {
        for (Ticket ticket : tickets.values()) ticket.world().removePluginChunkTickets(plugin);
        tickets.clear();
    }

    private boolean stillNeeded(World world, long chunk) {
        return tickets.values().stream().anyMatch(other -> other.world().equals(world) && other.chunks().contains(chunk));
    }

    private static long key(int x, int z) {
        return ((long) x << 32) | (z & 0xFFFFFFFFL);
    }

    private static int x(long key) {
        return (int) (key >> 32);
    }

    private static int z(long key) {
        return (int) key;
    }

    private record Ticket(World world, Set<Long> chunks) {
    }
}
