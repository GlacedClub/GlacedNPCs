package club.glaced.npcs.api.event;

import club.glaced.npcs.action.ClickType;
import club.glaced.npcs.npc.Npc;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

/**
 * Called on the server thread when a player clicks an NPC. Cancelling it stops phrases, actions and the shop.
 */
public final class NpcInteractEvent extends PlayerEvent implements Cancellable {

    private static final HandlerList HANDLERS = new HandlerList();

    private final Npc npc;
    private final ClickType click;
    private boolean cancelled;

    public NpcInteractEvent(Player player, Npc npc, ClickType click) {
        super(player);
        this.npc = npc;
        this.click = click;
    }

    public Npc getNpc() {
        return npc;
    }

    /**
     * {@link ClickType#LEFT} or {@link ClickType#RIGHT}, never {@link ClickType#ANY}.
     */
    public ClickType getClick() {
        return click;
    }

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
