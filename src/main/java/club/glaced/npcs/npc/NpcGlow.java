package club.glaced.npcs.npc;

import net.kyori.adventure.text.format.NamedTextColor;

import java.util.Locale;

/**
 * The glow outline of an NPC. {@link #NONE} turns it off.
 */
public enum NpcGlow {

    NONE(null, '7'),
    WHITE(NamedTextColor.WHITE, 'f'),
    AQUA(NamedTextColor.AQUA, 'b'),
    BLUE(NamedTextColor.BLUE, '9'),
    DARK_AQUA(NamedTextColor.DARK_AQUA, '3'),
    DARK_BLUE(NamedTextColor.DARK_BLUE, '1'),
    GREEN(NamedTextColor.GREEN, 'a'),
    DARK_GREEN(NamedTextColor.DARK_GREEN, '2'),
    YELLOW(NamedTextColor.YELLOW, 'e'),
    GOLD(NamedTextColor.GOLD, '6'),
    RED(NamedTextColor.RED, 'c'),
    DARK_RED(NamedTextColor.DARK_RED, '4'),
    LIGHT_PURPLE(NamedTextColor.LIGHT_PURPLE, 'd'),
    DARK_PURPLE(NamedTextColor.DARK_PURPLE, '5'),
    GRAY(NamedTextColor.GRAY, '7'),
    DARK_GRAY(NamedTextColor.DARK_GRAY, '8'),
    BLACK(NamedTextColor.BLACK, '0');

    private final NamedTextColor color;
    private final char legacyCode;

    NpcGlow(NamedTextColor color, char legacyCode) {
        this.color = color;
        this.legacyCode = legacyCode;
    }

    public boolean enabled() {
        return color != null;
    }

    public NamedTextColor color() {
        return color != null ? color : NamedTextColor.WHITE;
    }

    /**
     * The name of the glow in its own color, for menus.
     */
    public String displayName() {
        String words = name().charAt(0) + name().substring(1).toLowerCase(Locale.ROOT).replace('_', ' ');
        return "&" + legacyCode + words;
    }

    public NpcGlow next() {
        return values()[(ordinal() + 1) % values().length];
    }

    public NpcGlow previous() {
        return values()[(ordinal() + values().length - 1) % values().length];
    }
}
