package club.glaced.npcs.menu.editor;

import club.glaced.npcs.GlacedNPCs;
import club.glaced.npcs.config.Lang;
import club.glaced.npcs.menu.Button;
import club.glaced.npcs.menu.Menu;
import club.glaced.npcs.npc.Npc;
import club.glaced.npcs.npc.NpcSlot;
import club.glaced.npcs.util.item.ItemBuilder;
import club.glaced.npcs.util.text.Placeholder;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;


/**
 * Dresses an NPC with copies of the items the player holds. The player keeps the original items.
 */
final class EquipmentMenu extends Menu {

    private static final int FIRST_COLUMN = 2;

    private final Npc npc;

    EquipmentMenu(GlacedNPCs plugin, Player viewer, Npc npc) {
        super(plugin, viewer);
        this.npc = npc;
    }

    @Override
    protected String title() {
        return Placeholder.apply(messages().raw("menus.equipment.title"), Placeholder.of("npc", npc.id()));
    }

    @Override
    protected int rows() {
        return 3;
    }

    @Override
    protected void build() {
        frame();
        int column = FIRST_COLUMN;
        for (NpcSlot slot : NpcSlot.values()) set(1, column++, slotButton(slot));
        set(2, 4, backButton(() -> new NpcEditorMenu(plugin, viewer, npc).open()));
    }

    private Button slotButton(NpcSlot slot) {
        String name = messages().raw("options.slot." + slot.key());
        ItemStack worn = npc.equipment(slot).orElse(null);
        ItemStack icon = worn == null
                ? messages().icon(slot.placeholder(), "menus.equipment.empty", Placeholder.of("slot", name))
                : ItemBuilder.of(worn).lore(messages().lines("menus.equipment.worn.lore", Placeholder.of("slot", name)))
                        .hideAttributes().build();
        return Button.of(icon, click -> {
            if (click.isRight()) {
                npc.setEquipment(slot, null);
            } else {
                ItemStack held = viewer.getInventory().getItemInMainHand();
                if (held.getType().isAir()) {
                    plugin.messages().send(viewer, Lang.EQUIPMENT_HOLD_ITEM);
                    return;
                }
                npc.setEquipment(slot, held);
            }
            refresh();
        });
    }
}
