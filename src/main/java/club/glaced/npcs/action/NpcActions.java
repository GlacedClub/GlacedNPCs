package club.glaced.npcs.action;

import java.util.Optional;

/**
 * Reads actions written as {@code <left|right|any> <type> <value>}, for example
 * {@code right console give {player} diamond 1}.
 */
public final class NpcActions {

    private NpcActions() {
    }

    public static Optional<NpcAction> parse(String input) {
        String[] parts = input.trim().split(" ", 3);
        if (parts.length < 3 || parts[2].isBlank()) return Optional.empty();
        try {
            ClickType click = ClickType.parse(parts[0]);
            return ActionType.parse(parts[1]).map(type -> new NpcAction(click, type, parts[2]));
        } catch (IllegalArgumentException exception) {
            return Optional.empty();
        }
    }
}
