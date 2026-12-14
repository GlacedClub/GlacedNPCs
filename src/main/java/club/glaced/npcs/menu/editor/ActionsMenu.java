package club.glaced.npcs.menu.editor;

import club.glaced.npcs.GlacedNPCs;
import club.glaced.npcs.action.NpcAction;
import club.glaced.npcs.action.NpcActions;
import club.glaced.npcs.config.Lang;
import club.glaced.npcs.menu.Button;
import club.glaced.npcs.menu.PagedMenu;
import club.glaced.npcs.npc.Npc;
import club.glaced.npcs.util.text.Placeholder;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Locale;

/**
 * Lists the click actions of an NPC. Only admins reach it, because actions can run console commands.
 */
final class ActionsMenu extends PagedMenu<NpcAction> {

    private final Npc npc;

    ActionsMenu(GlacedNPCs plugin, Player viewer, Npc npc) {
        super(plugin, viewer);
        this.npc = npc;
    }

    @Override
    protected String title() {
        return Placeholder.apply(messages().raw("menus.actions.title"), Placeholder.of("npc", npc.id()));
    }

    @Override
    protected List<NpcAction> entries() {
        return npc.actions();
    }

    @Override
    protected Button entry(NpcAction action, int index) {
        return Button.of(messages().icon(Material.REPEATING_COMMAND_BLOCK, "menus.actions.entry",
                Placeholder.of("number", index + 1),
                Placeholder.of("click", action.click().name().toLowerCase(Locale.ROOT)),
                Placeholder.of("type", action.type().name().toLowerCase(Locale.ROOT)),
                Placeholder.of("value", action.value())), click -> {
            if (!click.isRight()) return;
            npc.removeAction(index);
            refresh();
        });
    }

    @Override
    protected void controls() {
        set(BOTTOM_ROW, 3, backButton(() -> new NpcEditorMenu(plugin, viewer, npc).open()));
        set(BOTTOM_ROW, 5, Button.of(messages().icon(Material.LIME_DYE, "menus.actions.add"),
                click -> plugin.prompts().ask(viewer, Lang.PROMPT_ACTION, answer -> {
                    NpcActions.parse(answer).ifPresentOrElse(action -> {
                        npc.addAction(action);
                        plugin.messages().send(viewer, Lang.ACTION_ADDED);
                    }, () -> plugin.messages().send(viewer, Lang.ACTION_INVALID));
                    reopen();
                }, this::reopen)));
    }

    private void reopen() {
        new ActionsMenu(plugin, viewer, npc).open();
    }
}
