package club.glaced.npcs.storage;

import club.glaced.npcs.action.ActionType;
import club.glaced.npcs.action.ClickType;
import club.glaced.npcs.action.NpcAction;
import club.glaced.npcs.npc.HandMovement;
import club.glaced.npcs.npc.Npc;
import club.glaced.npcs.npc.NpcGlow;
import club.glaced.npcs.npc.NpcManager;
import club.glaced.npcs.npc.NpcPhrases;
import club.glaced.npcs.npc.NpcPose;
import club.glaced.npcs.npc.NpcSkin;
import club.glaced.npcs.npc.NpcSlot;
import club.glaced.npcs.shop.ShopItem;
import club.glaced.npcs.util.Position;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Converts NPCs to and from their section in {@code npcs.yml}.
 */
final class NpcCodec {

    private NpcCodec() {
    }

    static void write(Npc npc, ConfigurationSection section) {
        npc.owner().ifPresent(owner -> section.set("owner", owner.toString()));
        npc.position().write(section.createSection("location"));
        section.set("name", npc.name());
        section.set("lines", npc.lines());
        npc.skin().ifPresent(skin -> {
            ConfigurationSection skinSection = section.createSection("skin");
            skinSection.set("source", skin.source());
            skinSection.set("texture", skin.texture());
            skinSection.set("signature", skin.signature());
        });
        section.set("mirror-skin", npc.mirrorSkin());
        section.set("pose", key(npc.pose()));
        section.set("look-at-players", npc.lookAtPlayers());
        section.set("hand-movement", key(npc.handMovement()));
        section.set("glow", key(npc.glow()));
        section.set("scale", npc.scale());
        npc.equipment().forEach((slot, item) -> section.set("equipment." + slot.key(), item));
        section.set("phrases.mode", key(npc.phrases().mode()));
        section.set("phrases.list", npc.phrases().list());
        section.set("actions", npc.actions().stream().map(NpcCodec::writeAction).toList());
        section.set("permission", npc.permission());
        section.set("chunk-loader", npc.chunkLoader());
        section.set("shop.enabled", npc.shop().enabled());
        section.set("shop.items", npc.shop().items().stream().map(NpcCodec::writeListing).toList());
    }

    static Npc read(NpcManager manager, String id, ConfigurationSection section) {
        String owner = section.getString("owner");
        ConfigurationSection location = section.getConfigurationSection("location");
        if (location == null) throw new IllegalArgumentException("missing location");

        Npc npc = manager.restore(id, owner == null ? null : UUID.fromString(owner), Position.read(location));
        npc.setName(section.getString("name", ""));
        npc.setLines(section.getStringList("lines"));
        ConfigurationSection skin = section.getConfigurationSection("skin");
        if (skin != null && skin.isString("texture") && skin.isString("signature")) {
            npc.setSkin(new NpcSkin(skin.getString("source", ""), skin.getString("texture"), skin.getString("signature")));
        }
        npc.setMirrorSkin(section.getBoolean("mirror-skin"));
        npc.setPose(parse(NpcPose.class, section.getString("pose"), NpcPose.STANDING));
        npc.setLookAtPlayers(section.getBoolean("look-at-players", true));
        npc.setHandMovement(parse(HandMovement.class, section.getString("hand-movement"), HandMovement.OFF));
        npc.setGlow(parse(NpcGlow.class, section.getString("glow"), NpcGlow.NONE));
        npc.setScale(section.getDouble("scale", 1.0));
        ConfigurationSection equipment = section.getConfigurationSection("equipment");
        if (equipment != null) {
            for (String key : equipment.getKeys(false)) {
                NpcSlot.parse(key).ifPresent(slot -> npc.setEquipment(slot, equipment.getItemStack(key)));
            }
        }
        npc.phrases().setMode(parse(NpcPhrases.Mode.class, section.getString("phrases.mode"), NpcPhrases.Mode.RANDOM));
        npc.phrases().replaceAll(section.getStringList("phrases.list"));
        for (Map<?, ?> action : section.getMapList("actions")) readAction(action).ifPresent(npc::addAction);
        npc.setPermission(section.getString("permission", ""));
        npc.setChunkLoader(section.getBoolean("chunk-loader"));
        npc.shop().setEnabled(section.getBoolean("shop.enabled"));
        for (Map<?, ?> listing : section.getMapList("shop.items")) {
            ShopItem item = readListing(listing);
            if (item != null) npc.shop().items().add(item);
        }
        return npc;
    }

    private static Map<String, Object> writeAction(NpcAction action) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("click", key(action.click()));
        map.put("type", key(action.type()));
        map.put("value", action.value());
        return map;
    }

    private static Optional<NpcAction> readAction(Map<?, ?> map) {
        ClickType click = parse(ClickType.class, String.valueOf(map.get("click")), null);
        ActionType type = parse(ActionType.class, String.valueOf(map.get("type")), null);
        Object value = map.get("value");
        if (click == null || type == null || value == null) return Optional.empty();
        return Optional.of(new NpcAction(click, type, String.valueOf(value)));
    }

    private static Map<String, Object> writeListing(ShopItem listing) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("item", listing.item());
        map.put("price", listing.price());
        map.put("stock", listing.stock());
        return map;
    }

    private static ShopItem readListing(Map<?, ?> map) {
        if (!(map.get("item") instanceof ItemStack item)) return null;
        double price = map.get("price") instanceof Number number ? number.doubleValue() : 0;
        int stock = map.get("stock") instanceof Number number ? number.intValue() : 0;
        return price > 0 ? new ShopItem(item, price, stock) : null;
    }

    private static String key(Enum<?> value) {
        return value.name().toLowerCase(Locale.ROOT);
    }

    private static <E extends Enum<E>> E parse(Class<E> type, String value, E fallback) {
        if (value == null) return fallback;
        try {
            return Enum.valueOf(type, value.toUpperCase(Locale.ROOT).replace('-', '_'));
        } catch (IllegalArgumentException exception) {
            return fallback;
        }
    }
}
