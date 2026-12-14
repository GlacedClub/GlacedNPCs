package club.glaced.npcs.api;

import club.glaced.npcs.npc.Npc;
import org.bukkit.Location;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * The NPCs of the server.
 */
public interface NpcRegistry {

    Optional<Npc> get(String id);

    Collection<Npc> all();

    /**
     * Creates and saves an NPC that belongs to the server.
     *
     * @throws IllegalArgumentException when the id is invalid or already used
     */
    Npc create(String id, Location location);

    /**
     * Creates and saves an NPC that belongs to a player, who can then edit it.
     *
     * @throws IllegalArgumentException when the id is invalid or already used
     */
    Npc create(String id, Location location, UUID owner);

    void remove(Npc npc);

    List<Npc> ownedBy(UUID owner);

    /**
     * Writes the current state of every NPC to disk.
     */
    void save();
}
