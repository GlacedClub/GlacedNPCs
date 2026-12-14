package club.glaced.npcs.util.text;

import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

record TextSpan(String text, Integer color, Set<TextStyle> styles) {

    TextSpan {
        styles = styles.isEmpty() ? EnumSet.noneOf(TextStyle.class) : EnumSet.copyOf(styles);
    }

    boolean sameStyle(Integer otherColor, Set<TextStyle> otherStyles) {
        return Objects.equals(color, otherColor) && styles.equals(otherStyles);
    }
}
