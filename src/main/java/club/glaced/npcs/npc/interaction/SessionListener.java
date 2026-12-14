package club.glaced.npcs.npc.interaction;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

/**
 * Forgets the cooldowns and phrase progress of players who leave.
 */
public final class SessionListener implements Listener {

    private final NpcInteractionHandler handler;

    public SessionListener(NpcInteractionHandler handler) {
        this.handler = handler;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        handler.forget(event.getPlayer());
    }
}
