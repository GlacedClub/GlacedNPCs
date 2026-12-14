package club.glaced.npcs.menu;

import club.glaced.npcs.GlacedNPCs;
import club.glaced.npcs.config.Messages;
import club.glaced.npcs.util.Sounds;
import club.glaced.npcs.util.text.Text;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

/**
 * Base class of every menu. Subclasses place their buttons in {@link #build()}, which runs again on every refresh.
 */
public abstract class Menu implements InventoryHolder {

    protected static final int ROW = 9;

    protected final GlacedNPCs plugin;
    protected final Player viewer;
    private final Map<Integer, Button> buttons = new HashMap<>();
    private Inventory inventory;

    protected Menu(GlacedNPCs plugin, Player viewer) {
        this.plugin = plugin;
        this.viewer = viewer;
    }

    protected abstract String title();

    protected abstract int rows();

    protected abstract void build();

    public void open() {
        inventory = Bukkit.createInventory(this, rows() * ROW, Text.legacy(title()));
        render();
        viewer.openInventory(inventory);
    }

    /**
     * Rebuilds the buttons in the open inventory, keeping the menu open.
     */
    public void refresh() {
        if (inventory == null) return;
        inventory.clear();
        render();
    }

    protected void onClose() {
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }

    protected Messages messages() {
        return plugin.messages();
    }

    protected void set(int slot, Button button) {
        buttons.put(slot, button);
    }

    protected void set(int row, int column, Button button) {
        set(row * ROW + column, button);
    }

    /**
     * Fills the outer frame of the menu with the decorative panes.
     */
    protected void frame() {
        ItemStack pane = messages().icon(Material.LIGHT_BLUE_STAINED_GLASS_PANE, "menus.common.frame");
        int size = rows() * ROW;
        for (int slot = 0; slot < size; slot++) {
            boolean edge = slot < ROW || slot >= size - ROW || slot % ROW == 0 || slot % ROW == ROW - 1;
            if (edge) set(slot, Button.display(pane));
        }
    }

    protected Button backButton(Runnable back) {
        return Button.of(messages().icon(Material.ARROW, "menus.common.back"), click -> back.run());
    }

    void click(int slot, MenuClick click) {
        Button button = buttons.get(slot);
        if (button == null) return;
        Sounds.play(click.player(), Sounds.CLICK);
        button.action().accept(click);
    }

    private void render() {
        buttons.clear();
        build();
        buttons.forEach((slot, button) -> inventory.setItem(slot, button.icon()));
    }
}
