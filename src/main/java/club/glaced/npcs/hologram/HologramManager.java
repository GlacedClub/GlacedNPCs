package club.glaced.npcs.hologram;

import club.glaced.npcs.api.HologramRegistry;
import club.glaced.npcs.config.Settings;
import club.glaced.npcs.storage.HologramStorage;
import club.glaced.npcs.util.Ids;
import club.glaced.npcs.util.Position;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class HologramManager implements HologramRegistry {

    private final Map<String, Hologram> holograms = new LinkedHashMap<>();
    private final Set<Hologram> attached = ConcurrentHashMap.newKeySet();
    private final HologramStorage storage;
    private Settings.Holograms settings;
    private BukkitTask refreshTask;

    public HologramManager(HologramStorage storage, Settings.Holograms settings) {
        this.storage = storage;
        this.settings = settings;
    }

    public void load() {
        for (Hologram hologram : storage.load(defaultStyle())) holograms.put(hologram.id(), hologram);
    }

    public void start(Plugin plugin) {
        stop();
        refreshTask = Bukkit.getScheduler().runTaskTimer(plugin, this::refresh, settings.refreshInterval(), settings.refreshInterval());
    }

    public void stop() {
        if (refreshTask != null) refreshTask.cancel();
        refreshTask = null;
    }

    public void reload(Plugin plugin, Settings.Holograms updated) {
        this.settings = updated;
        start(plugin);
    }

    public HologramStyle defaultStyle() {
        return new HologramStyle(1.0f, 0, settings.textShadow(), settings.lineSpacing(), settings.viewDistance());
    }

    @Override
    public Optional<Hologram> get(String id) {
        return Optional.ofNullable(holograms.get(id.toLowerCase(Locale.ROOT)));
    }

    @Override
    public Collection<Hologram> all() {
        return Collections.unmodifiableCollection(holograms.values());
    }

    @Override
    public Hologram create(String id, Location location, List<String> lines) {
        String key = id.toLowerCase(Locale.ROOT);
        if (!Ids.isValid(key)) throw new IllegalArgumentException("Invalid hologram id: " + id);
        if (holograms.containsKey(key)) throw new IllegalArgumentException("Hologram already exists: " + id);
        Hologram hologram = new Hologram(key, Position.of(location), Hologram.Anchor.TOP, defaultStyle(), lines);
        holograms.put(key, hologram);
        save();
        return hologram;
    }

    @Override
    public void remove(Hologram hologram) {
        hologram.hideAll();
        holograms.remove(hologram.id());
        save();
    }

    @Override
    public void save() {
        storage.save(holograms.values());
    }

    /**
     * Writes synchronously, for shutdown when async tasks can no longer run.
     */
    public void saveNow() {
        storage.saveNow(holograms.values());
    }

    /**
     * Registers a hologram owned by something else (such as an NPC name plate) so its placeholders refresh.
     */
    public void attach(Hologram hologram) {
        attached.add(hologram);
    }

    public void detach(Hologram hologram) {
        attached.remove(hologram);
    }

    public void hideAll() {
        holograms.values().forEach(Hologram::hideAll);
    }

    private void refresh() {
        for (Hologram hologram : holograms.values()) {
            if (hologram.hasPlaceholders()) hologram.refresh();
        }
        for (Hologram hologram : attached) {
            if (hologram.hasPlaceholders()) hologram.refresh();
        }
    }
}
