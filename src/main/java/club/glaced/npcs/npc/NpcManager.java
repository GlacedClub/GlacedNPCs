package club.glaced.npcs.npc;

import club.glaced.npcs.api.NpcRegistry;
import club.glaced.npcs.config.Settings;
import club.glaced.npcs.hologram.Hologram;
import club.glaced.npcs.hologram.HologramManager;
import club.glaced.npcs.npc.owner.ChunkLoaderService;
import club.glaced.npcs.storage.NpcStorage;
import club.glaced.npcs.util.Ids;
import club.glaced.npcs.util.Position;
import club.glaced.npcs.util.text.Placeholder;
import club.glaced.npcs.view.Viewable;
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
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class NpcManager implements NpcRegistry {

    private static final long AUTOSAVE_TICKS = 100L;
    private static final String NAMEPLATE_PREFIX = "npc:";

    private final Map<String, Npc> npcs = new LinkedHashMap<>();
    private final Map<Integer, Npc> byEntityId = new ConcurrentHashMap<>();
    private final NpcStorage storage;
    private final HologramManager holograms;
    private final ChunkLoaderService chunkLoader;
    private final NpcHooks hooks = new Hooks();
    private Settings.Npcs settings;
    private BukkitTask autosave;
    private boolean dirty;
    private boolean loading;

    public NpcManager(NpcStorage storage, HologramManager holograms, ChunkLoaderService chunkLoader, Settings.Npcs settings) {
        this.storage = storage;
        this.holograms = holograms;
        this.chunkLoader = chunkLoader;
        this.settings = settings;
    }

    public void load() {
        loading = true;
        try {
            storage.load(this).forEach(this::register);
        } finally {
            loading = false;
        }
    }

    public void start(Plugin plugin) {
        stop();
        autosave = Bukkit.getScheduler().runTaskTimer(plugin, this::saveIfDirty, AUTOSAVE_TICKS, AUTOSAVE_TICKS);
    }

    public void stop() {
        if (autosave != null) autosave.cancel();
        autosave = null;
    }

    public void reload(Settings.Npcs updated) {
        this.settings = updated;
    }

    public Settings.Npcs settings() {
        return settings;
    }

    @Override
    public Optional<Npc> get(String id) {
        return Optional.ofNullable(npcs.get(id.toLowerCase(Locale.ROOT)));
    }

    @Override
    public Collection<Npc> all() {
        return Collections.unmodifiableCollection(npcs.values());
    }

    @Override
    public Npc create(String id, Location location) {
        return create(id, location, null);
    }

    @Override
    public Npc create(String id, Location location, UUID owner) {
        String key = id.toLowerCase(Locale.ROOT);
        if (!Ids.isValid(key)) throw new IllegalArgumentException("Invalid NPC id: " + id);
        if (npcs.containsKey(key)) throw new IllegalArgumentException("NPC already exists: " + id);
        Npc npc = restore(key, owner, Position.of(location));
        npc.setName(Placeholder.apply(settings.defaultName(), Placeholder.of("name", key)));
        register(npc);
        save();
        return npc;
    }

    /**
     * Builds an NPC that is not registered yet, for storage to fill before {@link #register(Npc)}.
     */
    public Npc restore(String id, UUID owner, Position position) {
        Hologram nameplate = new Hologram(NAMEPLATE_PREFIX + id, position, Hologram.Anchor.BOTTOM,
                holograms.defaultStyle().withViewDistance(settings.viewDistance()), List.of());
        return new Npc(id, owner, position, hooks, nameplate, settings.viewDistance());
    }

    private void register(Npc npc) {
        npcs.put(npc.id(), npc);
        byEntityId.put(npc.entity().entityId(), npc);
        npc.entity().updateNameplate();
        holograms.attach(npc.entity().nameplate());
        chunkLoader.apply(npc);
    }

    @Override
    public void remove(Npc npc) {
        npc.entity().hideAll();
        holograms.detach(npc.entity().nameplate());
        chunkLoader.release(npc);
        npcs.remove(npc.id());
        byEntityId.remove(npc.entity().entityId());
        save();
    }

    @Override
    public List<Npc> ownedBy(UUID owner) {
        return npcs.values().stream().filter(npc -> npc.owner().map(owner::equals).orElse(false)).toList();
    }

    @Override
    public void save() {
        dirty = false;
        storage.save(npcs.values());
    }

    /**
     * Writes synchronously, for shutdown when async tasks can no longer run.
     */
    public void saveNow() {
        dirty = false;
        storage.saveNow(npcs.values());
    }

    /**
     * The NPC behind an entity id seen in a packet. Safe to call from the network thread.
     */
    public Optional<Npc> byEntityId(int entityId) {
        return Optional.ofNullable(byEntityId.get(entityId));
    }

    /**
     * What the view tracker shows to nearby players.
     */
    public Collection<? extends Viewable> viewables() {
        return npcs.values().stream().map(Npc::entity).toList();
    }

    public void hideAll() {
        npcs.values().forEach(npc -> npc.entity().hideAll());
    }

    private void saveIfDirty() {
        if (dirty) save();
    }

    private final class Hooks implements NpcHooks {

        @Override
        public void changed(Npc npc) {
            if (!loading) dirty = true;
        }

        @Override
        public void moved(Npc npc, Position from) {
            if (npcs.containsKey(npc.id())) chunkLoader.apply(npc);
        }
    }
}
