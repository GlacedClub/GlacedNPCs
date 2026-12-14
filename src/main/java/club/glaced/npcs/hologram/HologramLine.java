package club.glaced.npcs.hologram;

import org.bukkit.Material;

import java.util.Locale;

/**
 * One line of a hologram: text, or an item written as {@code item:diamond}.
 */
public sealed interface HologramLine permits HologramLine.Text, HologramLine.Item {

    String ITEM_PREFIX = "item:";

    static HologramLine parse(String raw) {
        if (raw.toLowerCase(Locale.ROOT).startsWith(ITEM_PREFIX)) {
            Material material = Material.matchMaterial(raw.substring(ITEM_PREFIX.length()).trim());
            if (material != null && material.isItem()) return new Item(raw, material);
        }
        return new Text(raw);
    }

    String raw();

    double height(double spacing);

    record Text(String raw) implements HologramLine {

        @Override
        public double height(double spacing) {
            return spacing;
        }
    }

    record Item(String raw, Material material) implements HologramLine {

        private static final double ITEM_HEIGHT_FACTOR = 2.0;

        @Override
        public double height(double spacing) {
            return spacing * ITEM_HEIGHT_FACTOR;
        }
    }
}
