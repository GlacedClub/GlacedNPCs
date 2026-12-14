package club.glaced.npcs.shop;

import java.util.ArrayList;
import java.util.List;

/**
 * The shop of an NPC. Players who own the NPC fill it; buyers open it with a right click.
 */
public final class Shop {

    private final List<ShopItem> items = new ArrayList<>();
    private boolean enabled;

    public boolean enabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public List<ShopItem> items() {
        return items;
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }
}
