package club.glaced.npcs.menu.admin;

import club.glaced.npcs.GlacedNPCs;
import club.glaced.npcs.config.Lang;
import club.glaced.npcs.hologram.Hologram;
import club.glaced.npcs.hologram.HologramStyle;
import club.glaced.npcs.menu.Button;
import club.glaced.npcs.menu.ConfirmMenu;
import club.glaced.npcs.menu.Menu;
import club.glaced.npcs.menu.MenuClick;
import club.glaced.npcs.util.Position;
import club.glaced.npcs.util.item.ItemBuilder;
import club.glaced.npcs.util.text.Placeholder;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Locale;

/**
 * The editor of one hologram: its lines, size, background and position.
 */
final class HologramEditorMenu extends Menu {

    private static final float MIN_SCALE = 0.1f;
    private static final float MAX_SCALE = 10f;
    private static final int BACKGROUND_NONE = 0;
    private static final int BACKGROUND_DEFAULT = 0x40000000;
    private static final int BACKGROUND_DARK = 0x80000000;

    private final Hologram hologram;

    HologramEditorMenu(GlacedNPCs plugin, Player viewer, Hologram hologram) {
        super(plugin, viewer);
        this.hologram = hologram;
    }

    @Override
    protected String title() {
        return Placeholder.apply(messages().raw("menus.hologram-editor.title"), Placeholder.of("hologram", hologram.id()));
    }

    @Override
    protected int rows() {
        return 5;
    }

    @Override
    protected void build() {
        frame();
        set(1, 2, Button.of(icon(Material.WRITABLE_BOOK, "lines", Placeholder.of("count", hologram.lines().size())),
                click -> new HologramLinesMenu(plugin, viewer, hologram).open()));
        set(1, 4, Button.of(icon(Material.SLIME_BALL, "scale", Placeholder.of("value", scaleText())), this::clickScale));
        set(1, 6, Button.of(icon(Material.BLACK_DYE, "background", Placeholder.of("value", backgroundText())),
                click -> cycleBackground()));
        set(2, 2, Button.of(ItemBuilder.of(icon(Material.GLOWSTONE_DUST, "shadow",
                        Placeholder.of("value", toggleText(hologram.style().shadow())))).glint(hologram.style().shadow()).build(),
                click -> change(hologram.style().withShadow(!hologram.style().shadow()))));
        set(2, 4, Button.of(icon(Material.ENDER_PEARL, "move"), click -> moveHere()));
        set(2, 6, Button.of(icon(Material.COMPASS, "teleport"), click -> teleport()));
        set(3, 4, Button.of(icon(Material.BARRIER, "remove"), click -> confirmRemove()));
        set(4, 0, backButton(() -> new HologramListMenu(plugin, viewer).open()));
    }

    private ItemStack icon(Material material, String key, Placeholder... placeholders) {
        return messages().icon(material, "menus.hologram-editor." + key, placeholders);
    }

    private void clickScale(MenuClick click) {
        float step = click.isShift() ? 1f : 0.1f;
        float scale = hologram.style().scale() + (click.isRight() ? -step : step);
        float clamped = Math.round(Math.max(MIN_SCALE, Math.min(MAX_SCALE, scale)) * 10) / 10f;
        change(hologram.style().withScale(clamped));
    }

    private void cycleBackground() {
        int current = hologram.style().background();
        int next = current == BACKGROUND_NONE ? BACKGROUND_DEFAULT : current == BACKGROUND_DEFAULT ? BACKGROUND_DARK : BACKGROUND_NONE;
        change(hologram.style().withBackground(next));
    }

    private void change(HologramStyle style) {
        hologram.setStyle(style);
        plugin.holograms().save();
        refresh();
    }

    private void moveHere() {
        hologram.teleport(Position.of(viewer.getLocation()));
        plugin.holograms().save();
        plugin.messages().send(viewer, Lang.HOLOGRAM_UPDATED, Placeholder.of("hologram", hologram.id()));
    }

    private void teleport() {
        Location location = hologram.position().toLocation();
        if (location == null) {
            plugin.messages().send(viewer, Lang.WORLD_NOT_LOADED, Placeholder.of("world", hologram.position().world()));
            return;
        }
        viewer.closeInventory();
        viewer.teleport(location);
    }

    private void confirmRemove() {
        new ConfirmMenu(plugin, viewer, hologram.id(), () -> {
            plugin.holograms().remove(hologram);
            plugin.messages().send(viewer, Lang.HOLOGRAM_REMOVED, Placeholder.of("hologram", hologram.id()));
            new HologramListMenu(plugin, viewer).open();
        }, () -> new HologramEditorMenu(plugin, viewer, hologram).open()).open();
    }

    private String scaleText() {
        return String.format(Locale.ROOT, "%.1f", hologram.style().scale());
    }

    private String backgroundText() {
        int background = hologram.style().background();
        String key = background == BACKGROUND_NONE ? "none" : background == BACKGROUND_DEFAULT ? "default" : "custom";
        return messages().raw("options.background." + key);
    }

    private String toggleText(boolean enabled) {
        return messages().raw(enabled ? "options.enabled" : "options.disabled");
    }
}
