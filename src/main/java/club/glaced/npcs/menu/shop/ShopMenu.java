package club.glaced.npcs.menu.shop;

import club.glaced.npcs.GlacedNPCs;
import club.glaced.npcs.config.Lang;
import club.glaced.npcs.menu.Button;
import club.glaced.npcs.menu.MenuClick;
import club.glaced.npcs.menu.PagedMenu;
import club.glaced.npcs.npc.Npc;
import club.glaced.npcs.shop.ShopItem;
import club.glaced.npcs.shop.ShopService;
import club.glaced.npcs.util.Sounds;
import club.glaced.npcs.util.text.Placeholder;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.List;

/**
 * The shop of an NPC as buyers see it.
 */
public final class ShopMenu extends PagedMenu<ShopItem> {

    private final Npc npc;

    public ShopMenu(GlacedNPCs plugin, Player viewer, Npc npc) {
        super(plugin, viewer);
        this.npc = npc;
    }

    @Override
    protected String title() {
        return Placeholder.apply(messages().raw("menus.shop.title"), Placeholder.of("npc", npc.name().isBlank() ? npc.id() : npc.name()));
    }

    @Override
    protected List<ShopItem> entries() {
        return List.copyOf(npc.shop().items());
    }

    @Override
    protected Button entry(ShopItem listing, int index) {
        return Button.of(ShopIcons.listing(messages(), plugin.shops(), listing, "menus.shop.entry.lore"), click -> buy(click, listing));
    }

    @Override
    protected void controls() {
        if (npc.shop().isEmpty()) {
            set(2, 4, Button.display(messages().icon(Material.STRUCTURE_VOID, "menus.shop.empty")));
        }
    }

    private void buy(MenuClick click, ShopItem listing) {
        int amount = click.isShift() ? listing.item().getMaxStackSize() : 1;
        ShopService.Purchase result = plugin.shops().buy(viewer, npc, listing, amount);
        switch (result) {
            case SUCCESS -> {
                Sounds.play(viewer, Sounds.SUCCESS);
                plugin.messages().send(viewer, Lang.SHOP_BOUGHT);
            }
            case OUT_OF_STOCK -> plugin.messages().send(viewer, Lang.SHOP_OUT_OF_STOCK);
            case NOT_ENOUGH_MONEY -> plugin.messages().send(viewer, Lang.SHOP_NOT_ENOUGH_MONEY);
            case OWN_SHOP -> plugin.messages().send(viewer, Lang.SHOP_OWN);
            case UNAVAILABLE -> plugin.messages().send(viewer, Lang.SHOP_UNAVAILABLE);
        }
        if (result != ShopService.Purchase.SUCCESS) Sounds.play(viewer, Sounds.ERROR);
        refresh();
    }
}
