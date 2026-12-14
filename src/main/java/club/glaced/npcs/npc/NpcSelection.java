package club.glaced.npcs.npc;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The NPC each sender is working on, so commands can leave the id out.
 */
public final class NpcSelection {

    private static final UUID CONSOLE = new UUID(0, 0);

    private final Map<UUID, String> selected = new ConcurrentHashMap<>();

    public void select(CommandSender sender, Npc npc) {
        selected.put(key(sender), npc.id());
    }

    public void clear(CommandSender sender) {
        selected.remove(key(sender));
    }

    /**
     * The id of the selected NPC, which may have been removed since it was selected.
     */
    public Optional<String> get(CommandSender sender) {
        return Optional.ofNullable(selected.get(key(sender)));
    }

    private static UUID key(CommandSender sender) {
        return sender instanceof Player player ? player.getUniqueId() : CONSOLE;
    }
}
