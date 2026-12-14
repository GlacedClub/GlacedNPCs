package club.glaced.npcs.menu;

import club.glaced.npcs.GlacedNPCs;
import club.glaced.npcs.config.Lang;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.scheduler.BukkitTask;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/**
 * Reads the next chat message of a player as the answer to a question, for text typed from menus.
 */
public final class ChatPrompt implements Listener {

    private static final long TIMEOUT_TICKS = 20L * 60;
    private static final String CANCEL_WORD = "cancel";

    private final GlacedNPCs plugin;
    private final Map<UUID, Pending> pending = new ConcurrentHashMap<>();

    public ChatPrompt(GlacedNPCs plugin) {
        this.plugin = plugin;
    }

    /**
     * Closes the menu, shows the question and waits for an answer. {@code onCancel} also runs on timeout.
     */
    public void ask(Player player, Lang question, Consumer<String> onAnswer, Runnable onCancel) {
        cancel(player.getUniqueId());
        player.closeInventory();
        plugin.messages().send(player, question);
        plugin.messages().send(player, Lang.PROMPT_CANCEL_HINT);
        BukkitTask timeout = Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (pending.remove(player.getUniqueId()) != null) {
                plugin.messages().send(player, Lang.PROMPT_EXPIRED);
                onCancel.run();
            }
        }, TIMEOUT_TICKS);
        pending.put(player.getUniqueId(), new Pending(onAnswer, onCancel, timeout));
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onChat(AsyncPlayerChatEvent event) {
        Pending prompt = pending.remove(event.getPlayer().getUniqueId());
        if (prompt == null) return;
        event.setCancelled(true);
        prompt.timeout().cancel();
        String answer = event.getMessage().trim();
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (answer.equalsIgnoreCase(CANCEL_WORD)) {
                plugin.messages().send(event.getPlayer(), Lang.PROMPT_CANCELLED);
                prompt.onCancel().run();
            } else {
                prompt.onAnswer().accept(answer);
            }
        });
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        cancel(event.getPlayer().getUniqueId());
    }

    private void cancel(UUID player) {
        Pending previous = pending.remove(player);
        if (previous != null) previous.timeout().cancel();
    }

    private record Pending(Consumer<String> onAnswer, Runnable onCancel, BukkitTask timeout) {
    }
}
