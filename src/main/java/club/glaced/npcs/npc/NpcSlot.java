package club.glaced.npcs.npc;

import com.github.retrooper.packetevents.protocol.player.EquipmentSlot;
import org.bukkit.Material;

import java.util.Locale;
import java.util.Optional;

/**
 * The six equipment slots of an NPC, with the icon shown while a slot is empty.
 */
public enum NpcSlot {

    HEAD(EquipmentSlot.HELMET, Material.LEATHER_HELMET),
    CHEST(EquipmentSlot.CHEST_PLATE, Material.LEATHER_CHESTPLATE),
    LEGS(EquipmentSlot.LEGGINGS, Material.LEATHER_LEGGINGS),
    FEET(EquipmentSlot.BOOTS, Material.LEATHER_BOOTS),
    HAND(EquipmentSlot.MAIN_HAND, Material.WOODEN_SWORD),
    OFF_HAND(EquipmentSlot.OFF_HAND, Material.SHIELD);

    private final EquipmentSlot packetSlot;
    private final Material placeholder;

    NpcSlot(EquipmentSlot packetSlot, Material placeholder) {
        this.packetSlot = packetSlot;
        this.placeholder = placeholder;
    }

    public EquipmentSlot packetSlot() {
        return packetSlot;
    }

    public Material placeholder() {
        return placeholder;
    }

    public String key() {
        return name().toLowerCase(Locale.ROOT).replace('_', '-');
    }

    public static Optional<NpcSlot> parse(String input) {
        for (NpcSlot slot : values()) {
            if (slot.key().equalsIgnoreCase(input) || slot.name().equalsIgnoreCase(input)) return Optional.of(slot);
        }
        return Optional.empty();
    }
}
