package club.glaced.npcs.packet;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.manager.server.ServerVersion;
import com.github.retrooper.packetevents.wrapper.PacketWrapper;
import io.github.retrooper.packetevents.util.SpigotReflectionUtil;
import org.bukkit.entity.Player;

/**
 * Single entry point for sending packets and reserving entity ids.
 */
public final class Packets {

    private Packets() {
    }

    public static void send(Player player, PacketWrapper<?> packet) {
        PacketEvents.getAPI().getPlayerManager().sendPacket(player, packet);
    }

    public static void send(Player player, PacketWrapper<?>... packets) {
        for (PacketWrapper<?> packet : packets) send(player, packet);
    }

    /**
     * An entity id that no real entity on the server will ever use.
     */
    public static int nextEntityId() {
        return SpigotReflectionUtil.generateEntityId();
    }

    public static boolean serverAtLeast(ServerVersion version) {
        return PacketEvents.getAPI().getServerManager().getVersion().isNewerThanOrEquals(version);
    }
}
