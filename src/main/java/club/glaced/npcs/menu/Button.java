package club.glaced.npcs.menu;

import org.bukkit.inventory.ItemStack;

import java.util.function.Consumer;

/**
 * An icon in a menu and what happens when it is clicked.
 */
public record Button(ItemStack icon, Consumer<MenuClick> action) {

    private static final Consumer<MenuClick> NOTHING = click -> {
    };

    public static Button of(ItemStack icon, Consumer<MenuClick> action) {
        return new Button(icon, action);
    }

    public static Button display(ItemStack icon) {
        return new Button(icon, NOTHING);
    }
}
