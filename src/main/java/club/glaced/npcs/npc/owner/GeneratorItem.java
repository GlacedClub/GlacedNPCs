package club.glaced.npcs.npc.owner;

import club.glaced.npcs.config.Messages;
import club.glaced.npcs.config.Settings;
import club.glaced.npcs.util.item.ItemBuilder;
import club.glaced.npcs.util.item.ItemTags;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

/**
 * The item players right click on the ground to place their own NPC.
 */
public final class GeneratorItem {

    private static final String TAG = "npc_generator";

    private final ItemTags tags;

    public GeneratorItem(Plugin plugin) {
        this.tags = new ItemTags(plugin, TAG);
    }

    public ItemStack create(Messages messages, Settings.PlayerNpcs settings, int amount) {
        ItemStack item = ItemBuilder.of(messages.icon(settings.generatorMaterial(), "items.generator"))
                .modelData(settings.generatorModelData())
                .glint(true)
                .amount(amount)
                .build();
        return tags.mark(item);
    }

    public boolean isGenerator(ItemStack item) {
        return tags.isMarked(item);
    }
}
