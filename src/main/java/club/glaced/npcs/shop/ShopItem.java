package club.glaced.npcs.shop;

import org.bukkit.inventory.ItemStack;

/**
 * An item for sale. A stock of {@link #UNLIMITED} never runs out, which is how admin shops work.
 */
public final class ShopItem {

    public static final int UNLIMITED = -1;

    private final ItemStack item;
    private double price;
    private int stock;

    public ShopItem(ItemStack item, double price, int stock) {
        this.item = item.clone();
        this.item.setAmount(1);
        this.price = price;
        this.stock = stock;
    }

    public ItemStack item() {
        return item.clone();
    }

    public double price() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int stock() {
        return stock;
    }

    public boolean unlimited() {
        return stock == UNLIMITED;
    }

    public void addStock(int amount) {
        if (!unlimited()) stock += amount;
    }

    public void takeStock(int amount) {
        if (!unlimited()) stock = Math.max(0, stock - amount);
    }

    public boolean matches(ItemStack other) {
        return other != null && item.isSimilar(other);
    }
}
