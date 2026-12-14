package club.glaced.npcs.menu.editor;

import club.glaced.npcs.GlacedNPCs;
import club.glaced.npcs.config.Lang;
import club.glaced.npcs.menu.Button;
import club.glaced.npcs.menu.ConfirmMenu;
import club.glaced.npcs.menu.PagedMenu;
import club.glaced.npcs.npc.Npc;
import club.glaced.npcs.util.text.Placeholder;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.function.Consumer;

/**
 * Adds, edits and removes the phrases an NPC says when it is clicked.
 */
final class PhrasesMenu extends PagedMenu<String> {

    private static final int MAX_LENGTH = 256;

    private final Npc npc;

    PhrasesMenu(GlacedNPCs plugin, Player viewer, Npc npc) {
        super(plugin, viewer);
        this.npc = npc;
    }

    @Override
    protected String title() {
        return Placeholder.apply(messages().raw("menus.phrases.title"), Placeholder.of("npc", npc.id()));
    }

    @Override
    protected List<String> entries() {
        return npc.phrases().list();
    }

    @Override
    protected Button entry(String phrase, int index) {
        return Button.of(messages().icon(Material.PAPER, "menus.phrases.entry",
                Placeholder.of("number", index + 1), Placeholder.of("phrase", phrase)), click -> {
            if (click.isRight()) {
                npc.phrases().remove(index);
                npc.markChanged();
                refresh();
            } else {
                ask(answer -> npc.phrases().set(index, answer));
            }
        });
    }

    @Override
    protected void controls() {
        set(BOTTOM_ROW, 2, backButton(() -> new NpcEditorMenu(plugin, viewer, npc).open()));
        set(BOTTOM_ROW, 4, Button.of(messages().icon(Material.LIME_DYE, "menus.phrases.add"),
                click -> ask(answer -> npc.phrases().add(answer))));
        set(BOTTOM_ROW, 5, Button.of(messages().icon(Material.COMPARATOR, "menus.phrases.mode",
                Placeholder.of("value", Options.phraseMode(messages(), npc.phrases().mode()))), click -> {
            npc.phrases().setMode(npc.phrases().mode().next());
            npc.markChanged();
            refresh();
        }));
        set(BOTTOM_ROW, 6, Button.of(messages().icon(Material.RED_DYE, "menus.phrases.clear"),
                click -> new ConfirmMenu(plugin, viewer, messages().raw("menus.phrases.clear-subject"), () -> {
                    npc.phrases().clear();
                    npc.markChanged();
                    reopen();
                }, this::reopen).open()));
    }

    private void ask(Consumer<String> apply) {
        plugin.prompts().ask(viewer, Lang.PROMPT_PHRASE, answer -> {
            if (answer.length() > MAX_LENGTH) {
                plugin.messages().send(viewer, Lang.PHRASE_TOO_LONG, Placeholder.of("max", MAX_LENGTH));
            } else {
                apply.accept(answer);
                npc.markChanged();
                plugin.messages().send(viewer, Lang.PHRASE_SAVED);
            }
            reopen();
        }, this::reopen);
    }

    private void reopen() {
        new PhrasesMenu(plugin, viewer, npc).open();
    }
}
