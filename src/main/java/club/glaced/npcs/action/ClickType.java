package club.glaced.npcs.action;

import java.util.Locale;

/**
 * Which mouse button triggers an action.
 */
public enum ClickType {

    LEFT,
    RIGHT,
    ANY;

    public boolean matches(ClickType performed) {
        return this == ANY || this == performed;
    }

    public static ClickType parse(String input) {
        return valueOf(input.toUpperCase(Locale.ROOT));
    }
}
