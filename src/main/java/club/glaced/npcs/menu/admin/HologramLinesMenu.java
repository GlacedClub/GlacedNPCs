package club.glaced.npcs.menu.admin;

import club.glaced.npcs.GlacedNPCs;
import club.glaced.npcs.config.Lang;
import club.glaced.npcs.hologram.Hologram;
import club.glaced.npcs.menu.Button;
import club.glaced.npcs.menu.PagedMenu;
import club.glaced.npcs.util.text.Placeholder;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.function.Consumer;

/**
 * Adds, edits and removes the lines of a hologram.
 */
final class HologramLinesMenu extends PagedMenu<String> {

    private final Hologram hologram;

    HologramLinesMenu(GlacedNPCs plugin, Player viewer, Hologram hologram) {
        super(plugin, viewer);
        this.hologram = hologram;
    }

    @Override
    protected String title() {
        return Placeholder.apply(messages().raw("menus.hologram-lines.title"), Placeholder.of("hologram", hologram.id()));
    }

    @Override
    protected List<String> entries() {
        return hologram.lines();
    }

    @Override
    protected Button entry(String line, int index) {
        return Button.of(messages().icon(Material.PAPER, "menus.hologram-lines.entry",
                Placeholder.of("number", index + 1), Placeholder.of("line", line)), click -> {
            if (click.isRight()) {
                hologram.removeLine(index);
                save();
                refresh();
            } else if (click.isShift()) {
                ask(answer -> hologram.insertLine(index, answer));
            } else {
                ask(answer -> hologram.setLine(index, answer));
            }
        });
    }

    @Override
    protected void controls() {
        set(BOTTOM_ROW, 3, backButton(() -> new HologramEditorMenu(plugin, viewer, hologram).open()));
        set(BOTTOM_ROW, 5, Button.of(messages().icon(Material.LIME_DYE, "menus.hologram-lines.add"),
                click -> ask(hologram::addLine)));
    }

    private void ask(Consumer<String> apply) {
        plugin.prompts().ask(viewer, Lang.PROMPT_HOLOGRAM_LINE, answer -> {
            apply.accept(answer);
            save();
            reopen();
        }, this::reopen);
    }

    private void save() {
        plugin.holograms().save();
    }

    private void reopen() {
        new HologramLinesMenu(plugin, viewer, hologram).open();
    }
}
