package club.glaced.npcs.menu.editor;

import club.glaced.npcs.config.Messages;
import club.glaced.npcs.npc.NpcPhrases;

import java.util.Locale;
import java.util.StringJoiner;

/**
 * Translated names of the values shown in editor menus.
 */
final class Options {

    static final double MIN_SCALE = 0.1;
    static final double MAX_SCALE = 5.0;

    private Options() {
    }

    static String phraseMode(Messages messages, NpcPhrases.Mode mode) {
        return messages.raw("options.phrase-mode." + key(mode));
    }

    static String toggle(Messages messages, boolean enabled) {
        return messages.raw(enabled ? "options.enabled" : "options.disabled");
    }

    /**
     * One line per value of an enum, with the current one highlighted, for a lore placeholder.
     */
    static <E extends Enum<E>> String choices(Messages messages, String group, E[] values, E current) {
        StringJoiner lines = new StringJoiner("\n");
        for (E value : values) {
            String name = messages.raw("options." + group + "." + key(value));
            lines.add(value == current ? "&a▪ " + name : "&8▪ &7" + name);
        }
        return lines.toString();
    }

    static String decimal(double value) {
        return String.format(Locale.ROOT, "%.1f", value);
    }

    private static String key(Enum<?> value) {
        return value.name().toLowerCase(Locale.ROOT).replace('_', '-');
    }
}
