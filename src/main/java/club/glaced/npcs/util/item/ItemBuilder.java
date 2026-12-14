package club.glaced.npcs.util.item;

import club.glaced.npcs.util.text.Text;
import org.bukkit.Material;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;
import java.util.function.Consumer;

/**
 * Fluent builder for menu icons and plugin items. Names and lore go through {@link Text}.
 */
public final class ItemBuilder {

    private final ItemStack item;

    private ItemBuilder(ItemStack item) {
        this.item = item;
    }

    public static ItemBuilder of(Material material) {
        return new ItemBuilder(new ItemStack(material));
    }

    public static ItemBuilder of(ItemStack item) {
        return new ItemBuilder(item.clone());
    }

    public ItemBuilder amount(int amount) {
        item.setAmount(Math.max(1, Math.min(amount, item.getMaxStackSize())));
        return this;
    }

    public ItemBuilder name(String name) {
        return meta(meta -> meta.setDisplayName(Text.legacy(name)));
    }

    public ItemBuilder lore(List<String> lore) {
        return meta(meta -> meta.setLore(Text.legacy(lore)));
    }

    public ItemBuilder glint(boolean glint) {
        return meta(meta -> meta.setEnchantmentGlintOverride(glint ? Boolean.TRUE : null));
    }

    public ItemBuilder hideAttributes() {
        return meta(meta -> meta.addItemFlags(ItemFlag.values()));
    }

    @SuppressWarnings("deprecation")
    public ItemBuilder modelData(int modelData) {
        if (modelData <= 0) return this;
        return meta(meta -> meta.setCustomModelData(modelData));
    }

    public ItemBuilder meta(Consumer<ItemMeta> editor) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return this;
        editor.accept(meta);
        item.setItemMeta(meta);
        return this;
    }

    public ItemStack build() {
        return item.clone();
    }
}
