package club.glaced.npcs.storage;

import club.glaced.npcs.npc.Npc;
import club.glaced.npcs.npc.NpcManager;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Reads and writes {@code npcs.yml}.
 */
public final class NpcStorage implements AutoCloseable {

    private static final String ROOT = "npcs";

    private final YamlStore store;
    private final Logger logger;

    public NpcStorage(File dataFolder, Logger logger) {
        this.store = new YamlStore(new File(dataFolder, "npcs.yml"), logger);
        this.logger = logger;
    }

    public List<Npc> load(NpcManager manager) {
        List<Npc> npcs = new ArrayList<>();
        ConfigurationSection root = store.read().getConfigurationSection(ROOT);
        if (root == null) return npcs;
        for (String id : root.getKeys(false)) {
            ConfigurationSection section = root.getConfigurationSection(id);
            if (section == null) continue;
            try {
                npcs.add(NpcCodec.read(manager, id, section));
            } catch (RuntimeException exception) {
                logger.log(Level.WARNING, "Skipping NPC '" + id + "': " + exception.getMessage(), exception);
            }
        }
        return npcs;
    }

    public void save(Collection<Npc> npcs) {
        store.write(serialize(npcs));
    }

    public void saveNow(Collection<Npc> npcs) {
        store.writeNow(serialize(npcs));
    }

    @Override
    public void close() {
        store.close();
    }

    private static YamlConfiguration serialize(Collection<Npc> npcs) {
        YamlConfiguration yaml = new YamlConfiguration();
        ConfigurationSection root = yaml.createSection(ROOT);
        for (Npc npc : npcs) NpcCodec.write(npc, root.createSection(npc.id()));
        return yaml;
    }
}
