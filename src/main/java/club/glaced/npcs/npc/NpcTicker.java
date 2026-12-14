package club.glaced.npcs.npc;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Turns heads toward nearby players and swings the arms of NPCs set to {@link HandMovement#AUTOMATIC}.
 */
public final class NpcTicker {

    private static final long PERIOD_TICKS = 2L;
    private static final int MIN_SWING_DELAY = 20;
    private static final int MAX_SWING_DELAY = 60;

    private final NpcManager manager;
    private final Map<Npc, Long> nextSwing = new WeakHashMap<>();
    private BukkitTask task;
    private long tick;

    public NpcTicker(NpcManager manager) {
        this.manager = manager;
    }

    public void start(Plugin plugin) {
        stop();
        task = Bukkit.getScheduler().runTaskTimer(plugin, this::tick, PERIOD_TICKS, PERIOD_TICKS);
    }

    public void stop() {
        if (task != null) task.cancel();
        task = null;
    }

    private void tick() {
        tick += PERIOD_TICKS;
        double lookDistance = manager.settings().lookDistance();
        for (Npc npc : manager.all()) {
            NpcEntity entity = npc.entity();
            if (entity.viewers().isEmpty()) continue;
            for (UUID viewer : entity.viewers()) {
                Player player = Bukkit.getPlayer(viewer);
                if (player != null) entity.look(player, lookDistance);
            }
            if (npc.handMovement() == HandMovement.AUTOMATIC && tick >= nextSwing.getOrDefault(npc, 0L)) {
                entity.swingArm();
                nextSwing.put(npc, tick + ThreadLocalRandom.current().nextInt(MIN_SWING_DELAY, MAX_SWING_DELAY + 1));
            }
        }
    }
}
