package club.glaced.npcs.api;

import club.glaced.npcs.hologram.Hologram;
import org.bukkit.Location;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * The saved holograms of the server.
 */
public interface HologramRegistry {

    Optional<Hologram> get(String id);

    Collection<Hologram> all();

    /**
     * Creates and saves a hologram whose top line is at {@code location}.
     *
     * @throws IllegalArgumentException when the id is invalid or already used
     */
    Hologram create(String id, Location location, List<String> lines);

    void remove(Hologram hologram);

    /**
     * Writes the current state of every hologram to disk.
     */
    void save();
}
