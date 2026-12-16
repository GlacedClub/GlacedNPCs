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
import java.util.List;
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
     * Fills the whole menu with decorative panes: light blue on the edges, white in the corners and gray inside.
     * Buttons placed afterwards replace the panes.
     */
    protected void frame() {
        Button edge = Button.display(pane(Material.LIGHT_BLUE_STAINED_GLASS_PANE));
        Button corner = Button.display(pane(Material.WHITE_STAINED_GLASS_PANE));
        Button inside = Button.display(pane(Material.GRAY_STAINED_GLASS_PANE));
        int size = rows() * ROW;
        for (int slot = 0; slot < size; slot++) {
            boolean top = slot < ROW;
            boolean bottom = slot >= size - ROW;
            boolean side = slot % ROW == 0 || slot % ROW == ROW - 1;
            boolean corners = (top || bottom) && side;
            set(slot, corners ? corner : top || bottom || side ? edge : inside);
        }
    }

    /**
     * Places buttons side by side on a row, centered between the frame's edges and with a gap in the middle
     * when there is an even number of them.
     */
    protected void row(int row, List<Button> buttons) {
        int count = buttons.size();
        if (count == 0) return;
        int[] columns = columns(count);
        for (int index = 0; index < count; index++) set(row, columns[index], buttons.get(index));
    }

    private static int[] columns(int count) {
        int center = ROW / 2;
        int[] columns = new int[count];
        if (count <= 3) {
            for (int index = 0; index < count; index++) columns[index] = center + (2 * index - (count - 1));
        } else if (count % 2 == 1) {
            for (int index = 0; index < count; index++) columns[index] = center - count / 2 + index;
        } else {
            int half = count / 2;
            for (int index = 0; index < half; index++) {
                columns[index] = center - half + index;
                columns[half + index] = center + 1 + index;
            }
        }
        return columns;
    }

    private ItemStack pane(Material material) {
        return messages().icon(material, "menus.common.frame");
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
