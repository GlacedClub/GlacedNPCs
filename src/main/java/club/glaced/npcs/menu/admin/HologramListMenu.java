package club.glaced.npcs.menu.admin;

import club.glaced.npcs.GlacedNPCs;
import club.glaced.npcs.Permissions;
import club.glaced.npcs.config.Lang;
import club.glaced.npcs.hologram.Hologram;
import club.glaced.npcs.menu.Button;
import club.glaced.npcs.menu.PagedMenu;
import club.glaced.npcs.util.Ids;
import club.glaced.npcs.util.Sounds;
import club.glaced.npcs.util.text.Placeholder;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * The main menu of {@code /hologram}: every hologram, with the way to create and edit them.
 */
public final class HologramListMenu extends PagedMenu<Hologram> {

    public HologramListMenu(GlacedNPCs plugin, Player viewer) {
        super(plugin, viewer);
    }

    @Override
    protected String title() {
        return Placeholder.apply(messages().raw("menus.hologram-list.title"),
                Placeholder.of("count", plugin.holograms().all().size()));
    }

    @Override
    protected List<Hologram> entries() {
        return plugin.holograms().all().stream().sorted(Comparator.comparing(Hologram::id)).toList();
    }

    @Override
    protected Button entry(Hologram hologram, int index) {
        String preview = hologram.lines().isEmpty() ? messages().raw("menus.common.none") : hologram.lines().get(0);
        return Button.of(messages().icon(Material.GLOW_ITEM_FRAME, "menus.hologram-list.entry",
                Placeholder.of("hologram", hologram.id()),
                Placeholder.of("preview", preview),
                Placeholder.of("lines", hologram.lines().size()),
                Placeholder.of("world", hologram.position().world()),
                Placeholder.of("x", (int) hologram.position().x()),
                Placeholder.of("y", (int) hologram.position().y()),
                Placeholder.of("z", (int) hologram.position().z())), click -> {
            if (click.isRight()) {
                teleport(hologram);
            } else {
                new HologramEditorMenu(plugin, viewer, hologram).open();
            }
        });
    }

    @Override
    protected void controls() {
        set(BOTTOM_ROW, 3, Button.of(messages().icon(Material.LIME_DYE, "menus.hologram-list.create"), click -> askId()));
        if (viewer.hasPermission(Permissions.COMMAND_NPC)) {
            set(BOTTOM_ROW, 4, Button.of(messages().icon(Material.PLAYER_HEAD, "menus.hologram-list.npcs"),
                    click -> new NpcListMenu(plugin, viewer).open()));
        }
    }

    private void askId() {
        plugin.prompts().ask(viewer, Lang.PROMPT_HOLOGRAM_ID, answer -> {
            String id = answer.toLowerCase(Locale.ROOT);
            if (!Ids.isValid(id)) {
                plugin.messages().send(viewer, Lang.INVALID_ID);
                Sounds.play(viewer, Sounds.ERROR);
                reopen();
            } else if (plugin.holograms().get(id).isPresent()) {
                plugin.messages().send(viewer, Lang.HOLOGRAM_EXISTS, Placeholder.of("hologram", id));
                Sounds.play(viewer, Sounds.ERROR);
                reopen();
            } else {
                Hologram hologram = plugin.holograms().create(id, viewer.getEyeLocation(),
                        List.of(plugin.messages().raw(Lang.HOLOGRAM_DEFAULT_LINE.path())));
                plugin.messages().send(viewer, Lang.HOLOGRAM_CREATED, Placeholder.of("hologram", id));
                Sounds.play(viewer, Sounds.SUCCESS);
                new HologramEditorMenu(plugin, viewer, hologram).open();
            }
        }, this::reopen);
    }

    private void teleport(Hologram hologram) {
        Location location = hologram.position().toLocation();
        if (location == null) {
            plugin.messages().send(viewer, Lang.WORLD_NOT_LOADED, Placeholder.of("world", hologram.position().world()));
            return;
        }
        viewer.closeInventory();
        viewer.teleport(location);
    }

    private void reopen() {
        new HologramListMenu(plugin, viewer).open();
    }
}
