package club.glaced.npcs.util.text;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

final class TextParser {

    private static final String GRADIENT_OPEN = "<gradient:";
    private static final String GRADIENT_CLOSE = "</gradient>";
    private static final int REPEATED_HEX_LENGTH = 12;
    private static final int[] LEGACY_COLORS = {
            0x000000, 0x0000AA, 0x00AA00, 0x00AAAA, 0xAA0000, 0xAA00AA, 0xFFAA00, 0xAAAAAA,
            0x555555, 0x5555FF, 0x55FF55, 0x55FFFF, 0xFF5555, 0xFF55FF, 0xFFFF55, 0xFFFFFF
    };

    private final List<TextSpan> spans = new ArrayList<>();
    private final StringBuilder buffer = new StringBuilder();
    private final Set<TextStyle> styles = EnumSet.noneOf(TextStyle.class);
    private Integer color;

    private TextParser() {
    }

    static List<TextSpan> parse(String input) {
        TextParser parser = new TextParser();
        parser.read(input);
        parser.flush();
        return parser.spans;
    }

    private void read(String input) {
        int index = 0;
        while (index < input.length()) {
            if (input.startsWith(GRADIENT_OPEN, index)) {
                int consumed = readGradient(input, index);
                if (consumed > 0) {
                    index += consumed;
                    continue;
                }
            }
            char current = input.charAt(index);
            if ((current == '&' || current == '§') && index + 1 < input.length()) {
                int consumed = readCode(input, index + 1);
                if (consumed > 0) {
                    index += consumed + 1;
                    continue;
                }
            }
            buffer.append(current);
            index++;
        }
    }

    private int readCode(String input, int index) {
        char code = Character.toLowerCase(input.charAt(index));
        if (code == '#' && index + 7 <= input.length()) {
            Integer rgb = parseHex(input.substring(index + 1, index + 7));
            if (rgb == null) return 0;
            changeColor(rgb);
            return 7;
        }
        if (code == 'x') {
            Integer rgb = parseRepeatedHex(input, index + 1);
            if (rgb == null) return 0;
            changeColor(rgb);
            return 1 + REPEATED_HEX_LENGTH;
        }
        int legacy = Character.digit(code, 16);
        if (legacy >= 0) {
            changeColor(LEGACY_COLORS[legacy]);
            return 1;
        }
        if (code == 'r') {
            flush();
            color = null;
            styles.clear();
            return 1;
        }
        TextStyle style = TextStyle.byCode(code);
        if (style == null) return 0;
        flush();
        styles.add(style);
        return 1;
    }

    private int readGradient(String input, int start) {
        int tagEnd = input.indexOf('>', start);
        int close = input.indexOf(GRADIENT_CLOSE, start);
        if (tagEnd < 0 || close < tagEnd) return 0;

        String[] stops = input.substring(start + GRADIENT_OPEN.length(), tagEnd).split(":");
        List<Integer> colors = new ArrayList<>();
        for (String stop : stops) {
            Integer rgb = parseHex(stop.startsWith("#") ? stop.substring(1) : stop);
            if (rgb == null) return 0;
            colors.add(rgb);
        }
        if (colors.size() < 2) return 0;

        flush();
        List<TextSpan> inner = parse(input.substring(tagEnd + 1, close));
        int length = inner.stream().mapToInt(span -> span.text().length()).sum();
        int position = 0;
        for (TextSpan span : inner) {
            Set<TextStyle> merged = EnumSet.copyOf(styles);
            merged.addAll(span.styles());
            for (char character : span.text().toCharArray()) {
                append(String.valueOf(character), Gradient.colorAt(colors, position++, length), merged);
            }
        }
        return close + GRADIENT_CLOSE.length() - start;
    }

    private void changeColor(int rgb) {
        flush();
        color = rgb;
        styles.clear();
    }

    private void flush() {
        if (buffer.isEmpty()) return;
        append(buffer.toString(), color, styles);
        buffer.setLength(0);
    }

    private void append(String text, Integer spanColor, Set<TextStyle> spanStyles) {
        if (!spans.isEmpty()) {
            TextSpan last = spans.getLast();
            if (last.sameStyle(spanColor, spanStyles)) {
                spans.set(spans.size() - 1, new TextSpan(last.text() + text, spanColor, spanStyles));
                return;
            }
        }
        spans.add(new TextSpan(text, spanColor, spanStyles));
    }

    /**
     * Reads the {@code §R§R§G§G§B§B} that follows {@code §x} in legacy hex colors.
     */
    private static Integer parseRepeatedHex(String input, int start) {
        if (start + REPEATED_HEX_LENGTH > input.length()) return null;
        StringBuilder digits = new StringBuilder();
        for (int offset = 0; offset < REPEATED_HEX_LENGTH; offset += 2) {
            char marker = input.charAt(start + offset);
            if (marker != '&' && marker != '\u00a7') return null;
            digits.append(input.charAt(start + offset + 1));
        }
        return parseHex(digits.toString());
    }

    private static Integer parseHex(String digits) {
        if (digits.length() != 6) return null;
        try {
            return Integer.parseInt(digits, 16);
        } catch (NumberFormatException exception) {
            return null;
        }
    }
}
