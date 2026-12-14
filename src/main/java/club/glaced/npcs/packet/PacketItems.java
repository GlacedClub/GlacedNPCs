package club.glaced.npcs.packet;

import com.github.retrooper.packetevents.protocol.item.ItemStack;
import io.github.retrooper.packetevents.util.SpigotConversionUtil;

/**
 * Converts Bukkit items to the items written in packets.
 */
public final class PacketItems {

    private PacketItems() {
    }

    public static ItemStack of(org.bukkit.inventory.ItemStack item) {
        if (item == null || item.getType().isAir()) return ItemStack.EMPTY;
        return SpigotConversionUtil.fromBukkitItemStack(item);
    }
}
