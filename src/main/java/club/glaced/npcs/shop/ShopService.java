package club.glaced.npcs.shop;

import club.glaced.npcs.Permissions;
import club.glaced.npcs.config.Settings;
import club.glaced.npcs.npc.Npc;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import java.util.Map;
import java.util.Optional;

/**
 * Buying from and stocking NPC shops. Every method runs on the server thread.
 */
public final class ShopService {

    private Optional<EconomyHook> economy = Optional.empty();
    private Settings.Shop settings;

    public ShopService(Settings.Shop settings) {
        this.settings = settings;
    }

    /**
     * Looks for the economy once every plugin is enabled, since economy plugins register late.
     */
    public boolean hookEconomy() {
        economy = EconomyHook.detect();
        return economy.isPresent();
    }

    public void reload(Settings.Shop updated) {
        this.settings = updated;
    }

    public boolean available() {
        return settings.enabled() && economy.isPresent();
    }

    public double maxPrice() {
        return settings.maxPrice();
    }

    public String format(double amount) {
        return economy.map(hook -> hook.format(amount)).orElse(String.format("%.2f", amount));
    }

    /**
     * How many items the shop of this NPC can list, from the permissions of its owner.
     */
    public int capacity(Npc npc) {
        if (npc.owner().isEmpty()) return settings.sizes().stream().max(Integer::compare).orElse(settings.defaultSize());
        Player owner = Bukkit.getPlayer(npc.owner().get());
        int size = owner != null ? Permissions.shopSize(owner, settings.defaultSize()) : settings.defaultSize();
        return settings.sizes().stream().filter(allowed -> allowed <= size).max(Integer::compare).orElse(settings.defaultSize());
    }

    /**
     * Sells {@code amount} of the item to the buyer and pays the owner of the NPC.
     */
    public Purchase buy(Player buyer, Npc npc, ShopItem listing, int amount) {
        if (economy.isEmpty()) return Purchase.UNAVAILABLE;
        if (npc.isOwnedBy(buyer)) return Purchase.OWN_SHOP;
        int quantity = listing.unlimited() ? amount : Math.min(amount, listing.stock());
        if (quantity <= 0) return Purchase.OUT_OF_STOCK;

        double cost = listing.price() * quantity;
        EconomyHook bank = economy.get();
        if (!bank.has(buyer, cost) || !bank.withdraw(buyer, cost)) return Purchase.NOT_ENOUGH_MONEY;
        npc.owner().map(Bukkit::getOfflinePlayer).ifPresent(owner -> bank.deposit(owner, cost));

        listing.takeStock(quantity);
        give(buyer, listing.item(), quantity);
        npc.markChanged();
        return Purchase.SUCCESS;
    }

    /**
     * Moves every item similar to the listing from the player's inventory into its stock.
     */
    public int restock(Player owner, Npc npc, ShopItem listing) {
        PlayerInventory inventory = owner.getInventory();
        int moved = 0;
        for (int slot = 0; slot < inventory.getStorageContents().length; slot++) {
            ItemStack item = inventory.getItem(slot);
            if (!listing.matches(item)) continue;
            moved += item.getAmount();
            inventory.setItem(slot, null);
        }
        listing.addStock(moved);
        if (moved > 0) npc.markChanged();
        return moved;
    }

    /**
     * Gives the remaining stock back to the owner and removes the listing.
     */
    public void withdraw(Player owner, Npc npc, ShopItem listing) {
        if (!listing.unlimited()) give(owner, listing.item(), listing.stock());
        npc.shop().items().remove(listing);
        npc.markChanged();
    }

    private static void give(Player player, ItemStack template, int amount) {
        int remaining = amount;
        while (remaining > 0) {
            ItemStack stack = template.clone();
            int size = Math.min(remaining, stack.getMaxStackSize());
            stack.setAmount(size);
            remaining -= size;
            Map<Integer, ItemStack> leftover = player.getInventory().addItem(stack);
            leftover.values().forEach(item -> player.getWorld().dropItemNaturally(player.getLocation(), item));
        }
    }

    public enum Purchase {
        SUCCESS,
        UNAVAILABLE,
        OWN_SHOP,
        OUT_OF_STOCK,
        NOT_ENOUGH_MONEY
    }
}
