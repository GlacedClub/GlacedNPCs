package club.glaced.npcs.menu.admin;

import club.glaced.npcs.GlacedNPCs;
import club.glaced.npcs.Permissions;
import club.glaced.npcs.config.Lang;
import club.glaced.npcs.menu.Button;
import club.glaced.npcs.menu.PagedMenu;
import club.glaced.npcs.menu.editor.NpcEditorMenu;
import club.glaced.npcs.npc.Npc;
import club.glaced.npcs.util.Ids;
import club.glaced.npcs.util.Sounds;
import club.glaced.npcs.util.item.Heads;
import club.glaced.npcs.util.text.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * The main menu of {@code /npc}: every NPC, with the way to create and edit them.
 */
public final class NpcListMenu extends PagedMenu<Npc> {

    public NpcListMenu(GlacedNPCs plugin, Player viewer) {
        super(plugin, viewer);
    }

    @Override
    protected String title() {
        return Placeholder.apply(messages().raw("menus.npc-list.title"), Placeholder.of("count", plugin.npcs().all().size()));
    }

    @Override
    protected List<Npc> entries() {
        return plugin.npcs().all().stream().sorted(Comparator.comparing(Npc::id)).toList();
    }

    @Override
    protected Button entry(Npc npc, int index) {
        ItemStack head = npc.skin().map(skin -> Heads.fromTexture(skin.texture())).orElseGet(() -> new ItemStack(Material.PLAYER_HEAD));
        String owner = npc.owner().map(uuid -> Bukkit.getOfflinePlayer(uuid).getName()).orElse(null);
        ItemStack icon = messages().icon(head, "menus.npc-list.entry",
                Placeholder.of("npc", npc.id()),
                Placeholder.of("name", npc.name().isBlank() ? messages().raw("menus.common.none") : npc.name()),
                Placeholder.of("owner", owner == null ? messages().raw("menus.common.none") : owner),
                Placeholder.of("world", npc.position().world()),
                Placeholder.of("x", (int) npc.position().x()),
                Placeholder.of("y", (int) npc.position().y()),
                Placeholder.of("z", (int) npc.position().z()));
        return Button.of(icon, click -> {
            if (click.isRight()) {
                teleport(npc);
            } else {
                new NpcEditorMenu(plugin, viewer, npc).open();
            }
        });
    }

    @Override
    protected void controls() {
        set(BOTTOM_ROW, 3, Button.of(messages().icon(Material.LIME_DYE, "menus.npc-list.create"), click -> askId()));
        if (viewer.hasPermission(Permissions.COMMAND_HOLOGRAM)) {
            set(BOTTOM_ROW, 4, Button.of(messages().icon(Material.GLOW_ITEM_FRAME, "menus.npc-list.holograms"),
                    click -> new HologramListMenu(plugin, viewer).open()));
        }
        set(BOTTOM_ROW, 5, Button.of(messages().icon(Material.COMPARATOR, "menus.npc-list.reload"), click -> {
            plugin.reload();
            plugin.messages().send(viewer, Lang.RELOADED);
            refresh();
        }));
    }

    private void askId() {
        plugin.prompts().ask(viewer, Lang.PROMPT_NPC_ID, answer -> {
            String id = answer.toLowerCase(Locale.ROOT);
            if (!Ids.isValid(id)) {
                plugin.messages().send(viewer, Lang.INVALID_ID);
                Sounds.play(viewer, Sounds.ERROR);
                reopen();
            } else if (plugin.npcs().get(id).isPresent()) {
                plugin.messages().send(viewer, Lang.NPC_EXISTS, Placeholder.of("npc", id));
                Sounds.play(viewer, Sounds.ERROR);
                reopen();
            } else {
                Npc npc = plugin.npcs().create(id, viewer.getLocation());
                plugin.messages().send(viewer, Lang.NPC_CREATED, Placeholder.of("npc", id));
                Sounds.play(viewer, Sounds.SUCCESS);
                new NpcEditorMenu(plugin, viewer, npc).open();
            }
        }, this::reopen);
    }

    private void teleport(Npc npc) {
        Location location = npc.position().toLocation();
        if (location == null) {
            plugin.messages().send(viewer, Lang.WORLD_NOT_LOADED, Placeholder.of("world", npc.position().world()));
            return;
        }
        viewer.closeInventory();
        viewer.teleport(location);
    }

    private void reopen() {
        new NpcListMenu(plugin, viewer).open();
    }
}
