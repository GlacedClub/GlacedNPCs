package club.glaced.npcs.npc.interaction;

import club.glaced.npcs.action.ClickType;
import club.glaced.npcs.npc.NpcManager;
import com.github.retrooper.packetevents.event.PacketListener;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.player.InteractionHand;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientInteractEntity;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

/**
 * Reads clicks on NPC entity ids from the network and hands them to the server thread.
 */
public final class NpcClickListener implements PacketListener {

    private final Plugin plugin;
    private final NpcManager npcs;
    private final NpcInteractionHandler handler;

    public NpcClickListener(Plugin plugin, NpcManager npcs, NpcInteractionHandler handler) {
        this.plugin = plugin;
        this.npcs = npcs;
        this.handler = handler;
    }

    @Override
    public void onPacketReceive(PacketReceiveEvent event) {
        if (event.getPacketType() != PacketType.Play.Client.INTERACT_ENTITY) return;
        WrapperPlayClientInteractEntity packet = new WrapperPlayClientInteractEntity(event);
        ClickType click = switch (packet.getAction()) {
            case ATTACK -> ClickType.LEFT;
            case INTERACT -> packet.getHand() == InteractionHand.MAIN_HAND ? ClickType.RIGHT : null;
            case INTERACT_AT -> null;
        };
        if (click == null) return;
        npcs.byEntityId(packet.getEntityId()).ifPresent(npc -> {
            Player player = event.getPlayer();
            if (player == null) return;
            Bukkit.getScheduler().runTask(plugin, () -> {
                if (player.isOnline()) handler.handle(player, npc, click);
            });
        });
    }
}
