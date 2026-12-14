package club.glaced.npcs.view;

import club.glaced.npcs.util.Position;
import org.bukkit.entity.Player;

import java.util.UUID;

/**
 * Something made only of packets, shown to the players near it by the {@link ViewTracker}.
 */
public interface Viewable {

    Position position();

    double viewDistance();

    boolean isViewer(UUID player);

    void show(Player player);

    void hide(Player player);

    /**
     * Drops a viewer without sending packets, for when the client has already lost the entity.
     */
    void forget(UUID player);
}
