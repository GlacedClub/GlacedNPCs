package club.glaced.npcs.menu.shop;

import club.glaced.npcs.config.Messages;
import club.glaced.npcs.shop.ShopItem;
import club.glaced.npcs.shop.ShopService;
import club.glaced.npcs.util.item.ItemBuilder;
import club.glaced.npcs.util.text.Placeholder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

/**
 * The icon of an item for sale: the item itself, with its price and stock added below its own lore.
 */
final class ShopIcons {

    private ShopIcons() {
    }

    static ItemStack listing(Messages messages, ShopService shops, ShopItem listing, String lorePath) {
        ItemStack item = listing.item();
        String stock = listing.unlimited() ? messages.raw("menus.shop.unlimited") : String.valueOf(listing.stock());
        List<String> lore = new ArrayList<>();
        ItemMeta meta = item.getItemMeta();
        if (meta != null && meta.getLore() != null) lore.addAll(meta.getLore());
        lore.addAll(messages.lines(lorePath,
                Placeholder.of("price", shops.format(listing.price())),
                Placeholder.of("stock", stock)));
        return ItemBuilder.of(item).lore(lore).build();
    }
}
