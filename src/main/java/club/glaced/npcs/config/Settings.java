package club.glaced.npcs.config;

import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * Typed, immutable view of {@code config.yml}. Reloading builds a new instance.
 */
public record Settings(
        String language,
        Npcs npcs,
        Holograms holograms,
        Skins skins,
        PlayerNpcs playerNpcs,
        ChunkLoader chunkLoader,
        Shop shop
) {

    public static Settings load(FileConfiguration config) {
        return new Settings(
                config.getString("language", "en"),
                Npcs.load(section(config, "npc")),
                Holograms.load(section(config, "hologram")),
                Skins.load(section(config, "skins")),
                PlayerNpcs.load(section(config, "player-npcs")),
                ChunkLoader.load(section(config, "chunk-loader")),
                Shop.load(section(config, "shop"))
        );
    }

    private static ConfigurationSection section(FileConfiguration config, String path) {
        ConfigurationSection section = config.getConfigurationSection(path);
        return section != null ? section : config.createSection(path);
    }

    public record Npcs(double viewDistance, double lookDistance, int updateInterval, long clickCooldownMillis,
                       String defaultName, boolean shiftClickEditor) {

        static Npcs load(ConfigurationSection section) {
            return new Npcs(
                    section.getDouble("view-distance", 48),
                    section.getDouble("look-distance", 8),
                    Math.max(1, section.getInt("update-interval", 10)),
                    section.getLong("click-cooldown-ms", 400),
                    section.getString("default-name", "&#7DD3FC{name}"),
                    section.getBoolean("shift-click-editor", true)
            );
        }
    }

    public record Holograms(double viewDistance, double lineSpacing, int refreshInterval, boolean textShadow) {

        static Holograms load(ConfigurationSection section) {
            return new Holograms(
                    section.getDouble("view-distance", 48),
                    section.getDouble("line-spacing", 0.28),
                    Math.max(1, section.getInt("refresh-interval", 20)),
                    section.getBoolean("text-shadow", true)
            );
        }
    }

    public record Skins(String mineSkinKey, long cacheMinutes) {

        static Skins load(ConfigurationSection section) {
            return new Skins(section.getString("mineskin-key", ""), section.getLong("cache-minutes", 60));
        }
    }

    public record PlayerNpcs(boolean enabled, int defaultLimit, boolean requireRegion, boolean requireOwner,
                             List<String> worlds, boolean returnItem, Material generatorMaterial, int generatorModelData) {

        static PlayerNpcs load(ConfigurationSection section) {
            Material material = Material.matchMaterial(section.getString("generator.material", "ARMOR_STAND"));
            return new PlayerNpcs(
                    section.getBoolean("enabled", true),
                    section.getInt("default-limit", 1),
                    section.getBoolean("require-region", true),
                    "owner".equalsIgnoreCase(section.getString("region-role", "owner")),
                    section.getStringList("worlds"),
                    section.getBoolean("return-item", true),
                    material != null ? material : Material.ARMOR_STAND,
                    section.getInt("generator.custom-model-data", 0)
            );
        }

        public boolean allowsWorld(String world) {
            return worlds.isEmpty() || worlds.contains(world);
        }
    }

    public record ChunkLoader(boolean enabled, int radius) {

        static ChunkLoader load(ConfigurationSection section) {
            return new ChunkLoader(section.getBoolean("enabled", true), Math.max(0, section.getInt("radius", 2)));
        }
    }

    public record Shop(boolean enabled, Set<Integer> sizes, int defaultSize, double maxPrice) {

        static Shop load(ConfigurationSection section) {
            Set<Integer> sizes = new TreeSet<>();
            for (int size : section.getIntegerList("sizes")) {
                if (size > 0 && size <= 45 && size % 9 == 0) sizes.add(size);
            }
            if (sizes.isEmpty()) sizes.addAll(List.of(9, 18, 27, 36, 45));
            return new Shop(
                    section.getBoolean("enabled", true),
                    sizes,
                    section.getInt("default-size", 9),
                    section.getDouble("max-price", 1_000_000_000)
            );
        }
    }
}
