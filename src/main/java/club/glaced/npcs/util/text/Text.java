package club.glaced.npcs.util.text;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;

import java.util.ArrayList;
import java.util.List;

/**
 * Turns the text written in configs and menus into what Minecraft shows.
 * <p>
 * Supported syntax: {@code &a} legacy codes, {@code &#7DD3FC} hex colors and
 * {@code <gradient:#7DD3FC:#FFFFFF>text</gradient>} gradients.
 */
public final class Text {

    private static final char SECTION = '§';

    private Text() {
    }

    /**
     * Formats the input into a legacy string, for item names, lore and inventory titles.
     */
    public static String legacy(String input) {
        if (input == null || input.isEmpty()) return "";
        StringBuilder out = new StringBuilder();
        for (TextSpan span : TextParser.parse(input)) {
            if (span.color() != null) out.append(hex(span.color()));
            for (TextStyle style : span.styles()) out.append(SECTION).append(style.code());
            out.append(span.text());
        }
        return out.toString();
    }

    /**
     * Formats every line with {@link #legacy(String)}.
     */
    public static List<String> legacy(List<String> lines) {
        List<String> formatted = new ArrayList<>(lines.size());
        for (String line : lines) formatted.add(legacy(line));
        return formatted;
    }

    /**
     * Formats the input into an Adventure component, for text sent through packets.
     */
    public static Component component(String input) {
        if (input == null || input.isEmpty()) return Component.empty();
        TextComponent.Builder builder = Component.text();
        for (TextSpan span : TextParser.parse(input)) {
            TextComponent.Builder part = Component.text().content(span.text());
            if (span.color() != null) part.color(TextColor.color(span.color()));
            for (TextStyle style : span.styles()) part.decoration(decoration(style), true);
            builder.append(part);
        }
        return builder.build();
    }

    private static String hex(int rgb) {
        String digits = String.format("%06x", rgb & 0xFFFFFF);
        StringBuilder out = new StringBuilder().append(SECTION).append('x');
        for (char digit : digits.toCharArray()) out.append(SECTION).append(digit);
        return out.toString();
    }

    private static TextDecoration decoration(TextStyle style) {
        return switch (style) {
            case BOLD -> TextDecoration.BOLD;
            case ITALIC -> TextDecoration.ITALIC;
            case UNDERLINED -> TextDecoration.UNDERLINED;
            case STRIKETHROUGH -> TextDecoration.STRIKETHROUGH;
            case OBFUSCATED -> TextDecoration.OBFUSCATED;
        };
    }
}
