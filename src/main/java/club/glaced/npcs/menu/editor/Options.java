package club.glaced.npcs.menu.editor;

import club.glaced.npcs.config.Messages;
import club.glaced.npcs.npc.HandMovement;
import club.glaced.npcs.npc.NpcPhrases;
import club.glaced.npcs.npc.NpcPose;

import java.util.Locale;

/**
 * Translated names of the values shown in editor menus.
 */
final class Options {

    static final double MIN_SCALE = 0.1;
    static final double MAX_SCALE = 5.0;

    private Options() {
    }

    static String pose(Messages messages, NpcPose pose) {
        return messages.raw("options.pose." + key(pose));
    }

    static String hand(Messages messages, HandMovement movement) {
        return messages.raw("options.hand." + key(movement));
    }

    static String phraseMode(Messages messages, NpcPhrases.Mode mode) {
        return messages.raw("options.phrase-mode." + key(mode));
    }

    static String toggle(Messages messages, boolean enabled) {
        return messages.raw(enabled ? "options.enabled" : "options.disabled");
    }

    static String decimal(double value) {
        return String.format(Locale.ROOT, "%.1f", value);
    }

    private static String key(Enum<?> value) {
        return value.name().toLowerCase(Locale.ROOT).replace('_', '-');
    }
}
