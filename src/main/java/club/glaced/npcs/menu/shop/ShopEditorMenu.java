package club.glaced.npcs.menu.shop;

import club.glaced.npcs.GlacedNPCs;
import club.glaced.npcs.config.Lang;
import club.glaced.npcs.menu.Button;
import club.glaced.npcs.menu.PagedMenu;
import club.glaced.npcs.menu.editor.NpcEditorMenu;
import club.glaced.npcs.npc.Npc;
import club.glaced.npcs.shop.ShopItem;
import club.glaced.npcs.util.Sounds;
import club.glaced.npcs.util.text.Placeholder;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.OptionalDouble;
import java.util.function.DoubleConsumer;

/**
 * Lets the owner of an NPC list items, set prices, restock and turn the shop on or off.
 */
public final class ShopEditorMenu extends PagedMenu<ShopItem> {

    private final Npc npc;

    public ShopEditorMenu(GlacedNPCs plugin, Player viewer, Npc npc) {
        super(plugin, viewer);
        this.npc = npc;
    }

    @Override
    protected String title() {
        return Placeholder.apply(messages().raw("menus.shop-editor.title"), Placeholder.of("npc", npc.id()));
    }

    @Override
    protected List<ShopItem> entries() {
        return List.copyOf(npc.shop().items());
    }

    @Override
    protected Button entry(ShopItem listing, int index) {
        String lore = listing.unlimited() ? "menus.shop-editor.entry.admin-lore" : "menus.shop-editor.entry.lore";
        return Button.of(ShopIcons.listing(messages(), plugin.shops(), listing, lore), click -> {
            if (click.isRight()) {
                plugin.shops().withdraw(viewer, npc, listing);
                refresh();
            } else if (click.isShift()) {
                int moved = plugin.shops().restock(viewer, npc, listing);
                plugin.messages().send(viewer, moved > 0 ? Lang.SHOP_RESTOCKED : Lang.SHOP_NOTHING_TO_RESTOCK,
                        Placeholder.of("amount", moved));
                refresh();
            } else {
                askPrice(price -> {
                    listing.setPrice(price);
                    npc.markChanged();
                });
            }
        });
    }

    @Override
    protected void controls() {
        set(BOTTOM_ROW, 2, backButton(() -> new NpcEditorMenu(plugin, viewer, npc).open()));
        set(BOTTOM_ROW, 4, Button.of(messages().icon(Material.HOPPER, "menus.shop-editor.add",
                Placeholder.of("count", npc.shop().items().size()),
                Placeholder.of("capacity", plugin.shops().capacity(npc))), click -> addHeldItem()));
        set(BOTTOM_ROW, 6, Button.of(messages().icon(npc.shop().enabled() ? Material.LIME_DYE : Material.GRAY_DYE,
                "menus.shop-editor.toggle", Placeholder.of("value", messages().raw(
                        npc.shop().enabled() ? "options.enabled" : "options.disabled"))), click -> {
            npc.shop().setEnabled(!npc.shop().enabled());
            npc.markChanged();
            refresh();
        }));
    }

    private void addHeldItem() {
        if (npc.shop().items().size() >= plugin.shops().capacity(npc)) {
            plugin.messages().send(viewer, Lang.SHOP_FULL);
            Sounds.play(viewer, Sounds.ERROR);
            return;
        }
        ItemStack held = viewer.getInventory().getItemInMainHand();
        if (held.getType().isAir()) {
            plugin.messages().send(viewer, Lang.SHOP_HOLD_ITEM);
            return;
        }
        ItemStack template = held.clone();
        askPrice(price -> {
            boolean adminShop = npc.owner().isEmpty();
            ShopItem listing = new ShopItem(template, price, adminShop ? ShopItem.UNLIMITED : 0);
            npc.shop().items().add(listing);
            if (!adminShop) plugin.shops().restock(viewer, npc, listing);
            npc.markChanged();
            plugin.messages().send(viewer, Lang.SHOP_ITEM_ADDED);
        });
    }

    private void askPrice(DoubleConsumer apply) {
        plugin.prompts().ask(viewer, Lang.PROMPT_PRICE, answer -> {
            OptionalDouble price = parsePrice(answer);
            if (price.isPresent()) {
                apply.accept(price.getAsDouble());
            } else {
                plugin.messages().send(viewer, Lang.SHOP_INVALID_PRICE,
                        Placeholder.of("max", plugin.shops().format(plugin.shops().maxPrice())));
            }
            reopen();
        }, this::reopen);
    }

    private OptionalDouble parsePrice(String input) {
        try {
            double price = Double.parseDouble(input.replace(',', '.'));
            if (price <= 0 || price > plugin.shops().maxPrice() || Double.isNaN(price)) return OptionalDouble.empty();
            return OptionalDouble.of(Math.round(price * 100) / 100.0);
        } catch (NumberFormatException exception) {
            return OptionalDouble.empty();
        }
    }

    private void reopen() {
        new ShopEditorMenu(plugin, viewer, npc).open();
    }
}
