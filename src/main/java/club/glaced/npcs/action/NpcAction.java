package club.glaced.npcs.action;

import club.glaced.npcs.util.text.Placeholder;
import club.glaced.npcs.util.text.PlaceholderHook;

/**
 * Something that happens when a player clicks an NPC.
 * <p>
 * The value accepts {@code {player}}, {@code {npc}} and PlaceholderAPI placeholders.
 */
public record NpcAction(ClickType click, ActionType type, String value) {

    public void run(ActionContext context) {
        String resolved = Placeholder.apply(value,
                Placeholder.of("player", context.player().getName()),
                Placeholder.of("npc", context.npc().id()));
        type.execute(context, PlaceholderHook.apply(context.player(), resolved));
    }
}
