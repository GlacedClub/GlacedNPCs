package club.glaced.npcs.view;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * Shows every registered {@link Viewable} to the players in range and hides it from the others.
 */
public final class ViewTracker {

    private final List<Supplier<? extends Collection<? extends Viewable>>> sources = new ArrayList<>();
    private BukkitTask task;

    public void register(Supplier<? extends Collection<? extends Viewable>> source) {
        sources.add(source);
    }

    public void start(Plugin plugin, int intervalTicks) {
        stop();
        task = Bukkit.getScheduler().runTaskTimer(plugin, () -> update(), 1L, intervalTicks);
    }

    public void stop() {
        if (task != null) task.cancel();
        task = null;
    }

    public void update() {
        List<Viewable> viewables = snapshot();
        for (Player player : Bukkit.getOnlinePlayers()) update(player, viewables);
    }

    public void update(Player player) {
        update(player, snapshot());
    }

    private void update(Player player, List<Viewable> viewables) {
        Location location = player.getLocation();
        UUID id = player.getUniqueId();
        for (Viewable viewable : viewables) {
            boolean inRange = viewable.position().isIn(location.getWorld())
                    && viewable.position().distanceSquared(location) <= square(viewable.viewDistance());
            boolean viewer = viewable.isViewer(id);
            if (inRange && !viewer) viewable.show(player);
            else if (!inRange && viewer) viewable.hide(player);
        }
    }

    private List<Viewable> snapshot() {
        List<Viewable> viewables = new ArrayList<>();
        for (Supplier<? extends Collection<? extends Viewable>> source : sources) viewables.addAll(source.get());
        return viewables;
    }

    public void forget(UUID player) {
        for (Supplier<? extends Collection<? extends Viewable>> source : sources) {
            for (Viewable viewable : source.get()) viewable.forget(player);
        }
    }

    private static double square(double value) {
        return value * value;
    }
}
