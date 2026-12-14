package club.glaced.npcs.storage;

import club.glaced.npcs.hologram.Hologram;
import club.glaced.npcs.hologram.HologramStyle;
import club.glaced.npcs.util.Position;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Reads and writes {@code holograms.yml}.
 */
public final class HologramStorage implements AutoCloseable {

    private static final String ROOT = "holograms";

    private final YamlStore store;
    private final Logger logger;

    public HologramStorage(File dataFolder, Logger logger) {
        this.store = new YamlStore(new File(dataFolder, "holograms.yml"), logger);
        this.logger = logger;
    }

    public List<Hologram> load(HologramStyle defaults) {
        List<Hologram> holograms = new ArrayList<>();
        ConfigurationSection root = store.read().getConfigurationSection(ROOT);
        if (root == null) return holograms;
        for (String id : root.getKeys(false)) {
            ConfigurationSection section = root.getConfigurationSection(id);
            ConfigurationSection location = section == null ? null : section.getConfigurationSection("location");
            if (location == null) {
                logger.log(Level.WARNING, "Skipping hologram '" + id + "': missing location");
                continue;
            }
            HologramStyle style = new HologramStyle(
                    (float) section.getDouble("scale", defaults.scale()),
                    section.getInt("background", defaults.background()),
                    section.getBoolean("shadow", defaults.shadow()),
                    defaults.spacing(),
                    section.getDouble("view-distance", defaults.viewDistance()));
            holograms.add(new Hologram(id, Position.read(location), Hologram.Anchor.TOP, style, section.getStringList("lines")));
        }
        return holograms;
    }

    public void save(Collection<Hologram> holograms) {
        store.write(serialize(holograms));
    }

    public void saveNow(Collection<Hologram> holograms) {
        store.writeNow(serialize(holograms));
    }

    @Override
    public void close() {
        store.close();
    }

    private static YamlConfiguration serialize(Collection<Hologram> holograms) {
        YamlConfiguration yaml = new YamlConfiguration();
        ConfigurationSection root = yaml.createSection(ROOT);
        for (Hologram hologram : holograms) {
            ConfigurationSection section = root.createSection(hologram.id());
            hologram.position().write(section.createSection("location"));
            section.set("lines", hologram.lines());
            section.set("scale", hologram.style().scale());
            section.set("background", hologram.style().background());
            section.set("shadow", hologram.style().shadow());
            section.set("view-distance", hologram.style().viewDistance());
        }
        return yaml;
    }
}
