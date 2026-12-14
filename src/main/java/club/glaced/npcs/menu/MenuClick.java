package club.glaced.npcs.menu;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

/**
 * A click on a menu button.
 */
public record MenuClick(Player player, ClickType type) {

    public boolean isRight() {
        return type.isRightClick();
    }

    public boolean isShift() {
        return type.isShiftClick();
    }
}
