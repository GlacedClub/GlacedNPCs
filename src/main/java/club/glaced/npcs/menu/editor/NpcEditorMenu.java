package club.glaced.npcs.menu.editor;

import club.glaced.npcs.GlacedNPCs;
import club.glaced.npcs.Permissions;
import club.glaced.npcs.config.Lang;
import club.glaced.npcs.menu.Button;
import club.glaced.npcs.menu.ConfirmMenu;
import club.glaced.npcs.menu.Menu;
import club.glaced.npcs.menu.admin.NpcListMenu;
import club.glaced.npcs.menu.MenuClick;
import club.glaced.npcs.menu.shop.ShopEditorMenu;
import club.glaced.npcs.npc.Npc;
import club.glaced.npcs.npc.NpcSkin;
import club.glaced.npcs.util.Sounds;
import club.glaced.npcs.util.item.Heads;
import club.glaced.npcs.util.text.Placeholder;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

/**
 * The main editor of an NPC, opened by its owner with a shift right click or by admins with {@code /npc edit}.
 */
public final class NpcEditorMenu extends Menu {

    private static final int MAX_NAME_LENGTH = 48;
    private static final String URL_PREFIX = "http";
    private static final String CLEAR_WORD = "none";

    private final Npc npc;

    public NpcEditorMenu(GlacedNPCs plugin, Player viewer, Npc npc) {
        super(plugin, viewer);
        this.npc = npc;
    }

    @Override
    public void open() {
        plugin.selection().select(viewer, npc);
        super.open();
    }

    @Override
    protected String title() {
        return Placeholder.apply(messages().raw("menus.editor.title"), Placeholder.of("npc", npc.id()));
    }

    @Override
    protected int rows() {
        return 5;
    }

    @Override
    protected void build() {
        frame();
        boolean admin = viewer.hasPermission(Permissions.ADMIN);

        set(1, 1, Button.of(icon(Material.NAME_TAG, "name", Placeholder.of("value", display(npc.name()))), click -> askName()));
        set(1, 3, Button.of(skinIcon(), this::clickSkin));
        set(1, 5, Button.of(icon(Material.ARMOR_STAND, "pose", Placeholder.of("value", Options.pose(messages(), npc.pose()))),
                click -> {
                    npc.setPose(click.isRight() ? npc.pose().previous() : npc.pose().next());
                    refresh();
                }));
        set(1, 7, Button.of(icon(Material.WRITABLE_BOOK, "phrases", Placeholder.of("count", npc.phrases().size())),
                click -> new PhrasesMenu(plugin, viewer, npc).open()));

        set(2, 1, Button.of(icon(Material.IRON_SWORD, "hand",
                Placeholder.of("value", Options.hand(messages(), npc.handMovement()))), click -> {
            npc.setHandMovement(npc.handMovement().next());
            refresh();
        }));
        set(2, 3, Button.of(icon(Material.ENDER_EYE, "look", Placeholder.of("value", Options.toggle(messages(), npc.lookAtPlayers()))),
                click -> {
                    npc.setLookAtPlayers(!npc.lookAtPlayers());
                    refresh();
                }));
        if (viewer.hasPermission(Permissions.FEATURE_GLOW)) {
            set(2, 5, Button.of(icon(Material.GLOWSTONE_DUST, "glow", Placeholder.of("value", npc.glow().displayName())), click -> {
                npc.setGlow(click.isRight() ? npc.glow().previous() : npc.glow().next());
                refresh();
            }));
        }
        set(2, 7, Button.of(icon(Material.LEATHER_CHESTPLATE, "equipment"), click -> new EquipmentMenu(plugin, viewer, npc).open()));

        if (plugin.chunkLoader().settings().enabled() && viewer.hasPermission(Permissions.FEATURE_CHUNK_LOADER)) {
            set(3, 1, Button.of(icon(Material.ENDER_PEARL, "chunk-loader",
                    Placeholder.of("value", Options.toggle(messages(), npc.chunkLoader())),
                    Placeholder.of("radius", plugin.chunkLoader().settings().radius())), click -> {
                npc.setChunkLoader(!npc.chunkLoader());
                refresh();
            }));
        }
        if (plugin.shops().available() && viewer.hasPermission(Permissions.FEATURE_SHOP)) {
            set(3, 3, Button.of(icon(Material.EMERALD, "shop",
                    Placeholder.of("value", Options.toggle(messages(), npc.shop().enabled())),
                    Placeholder.of("count", npc.shop().items().size())), click -> new ShopEditorMenu(plugin, viewer, npc).open()));
        }
        if (admin) {
            set(3, 5, Button.of(icon(Material.COMMAND_BLOCK, "actions", Placeholder.of("count", npc.actions().size())),
                    click -> new ActionsMenu(plugin, viewer, npc).open()));
            set(3, 7, Button.of(icon(Material.SLIME_BALL, "scale", Placeholder.of("value", Options.decimal(npc.scale()))),
                    this::clickScale));
        }

        set(4, 4, Button.of(icon(Material.BARRIER, "remove"), click -> confirmRemove()));
        set(4, 8, Button.of(messages().icon(Material.LIME_DYE, "menus.editor-done"), click -> viewer.closeInventory()));
        if (viewer.hasPermission(Permissions.COMMAND_NPC)) {
            set(4, 0, backButton(() -> new NpcListMenu(plugin, viewer).open()));
        }
    }

    private ItemStack icon(Material material, String key, Placeholder... placeholders) {
        return messages().icon(material, "menus.editor." + key, placeholders);
    }

    private ItemStack skinIcon() {
        ItemStack head = npc.skin().map(skin -> Heads.fromTexture(skin.texture())).orElseGet(() -> new ItemStack(Material.PLAYER_HEAD));
        String source = npc.mirrorSkin() ? messages().raw("menus.editor.skin.mirror") : npc.skin().map(NpcSkin::source)
                .orElse(messages().raw("menus.common.none"));
        return messages().icon(head, "menus.editor.skin", Placeholder.of("value", source));
    }

    private void clickSkin(MenuClick click) {
        if (click.isRight()) {
            if (!viewer.hasPermission(Permissions.FEATURE_MIRROR_SKIN)) return;
            npc.setMirrorSkin(!npc.mirrorSkin());
            refresh();
            return;
        }
        plugin.prompts().ask(viewer, Lang.PROMPT_SKIN, answer -> {
            plugin.messages().send(viewer, Lang.SKIN_LOADING, Placeholder.of("skin", answer));
            var request = answer.startsWith(URL_PREFIX) ? plugin.skins().byUrl(answer) : plugin.skins().byName(answer);
            request.thenAccept(skin -> {
                if (skin.isPresent()) {
                    npc.setMirrorSkin(false);
                    npc.setSkin(skin.get());
                    plugin.messages().send(viewer, Lang.SKIN_SET, Placeholder.of("skin", answer));
                    Sounds.play(viewer, Sounds.SUCCESS);
                } else {
                    plugin.messages().send(viewer, answer.startsWith(URL_PREFIX) && !plugin.skins().canUseUrls()
                            ? Lang.SKIN_URL_DISABLED : Lang.SKIN_NOT_FOUND, Placeholder.of("skin", answer));
                    Sounds.play(viewer, Sounds.ERROR);
                }
                reopen();
            });
        }, this::reopen);
    }

    private void askName() {
        plugin.prompts().ask(viewer, Lang.PROMPT_NAME, answer -> {
            if (answer.length() > MAX_NAME_LENGTH) {
                plugin.messages().send(viewer, Lang.NAME_TOO_LONG, Placeholder.of("max", MAX_NAME_LENGTH));
            } else {
                npc.setName(answer.equalsIgnoreCase(CLEAR_WORD) ? "" : answer);
                plugin.messages().send(viewer, Lang.NAME_SET);
            }
            reopen();
        }, this::reopen);
    }

    private void clickScale(MenuClick click) {
        double step = click.isShift() ? 1.0 : 0.1;
        double scale = npc.scale() + (click.isRight() ? -step : step);
        npc.setScale(Math.round(Math.max(Options.MIN_SCALE, Math.min(Options.MAX_SCALE, scale)) * 10) / 10.0);
        refresh();
    }

    private void confirmRemove() {
        new ConfirmMenu(plugin, viewer, npc.id(), () -> {
            viewer.closeInventory();
            plugin.ownership().remove(npc, viewer);
        }, this::reopen).open();
    }

    private void reopen() {
        new NpcEditorMenu(plugin, viewer, npc).open();
    }

    private String display(String value) {
        return value.isBlank() ? messages().raw("menus.common.none") : value;
    }
}
