package club.glaced.npcs.util;

import org.bukkit.entity.Player;

/**
 * Sounds are played by key so the same jar works whether the server exposes them as an enum or a registry.
 */
public final class Sounds {

    public static final String CLICK = "minecraft:ui.button.click";
    public static final String SUCCESS = "minecraft:entity.experience_orb.pickup";
    public static final String ERROR = "minecraft:block.note_block.bass";
    public static final String OPEN = "minecraft:block.amethyst_block.chime";

    private Sounds() {
    }

    public static void play(Player player, String sound) {
        play(player, sound, 0.6f, 1.2f);
    }

    public static void play(Player player, String sound, float volume, float pitch) {
        player.playSound(player.getLocation(), sound, volume, pitch);
    }
}
