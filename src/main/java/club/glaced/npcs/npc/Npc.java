package club.glaced.npcs.npc;

import club.glaced.npcs.action.NpcAction;
import club.glaced.npcs.hologram.Hologram;
import club.glaced.npcs.shop.Shop;
import club.glaced.npcs.util.Position;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * A player-shaped NPC made only of packets.
 * <p>
 * Every setter updates the players who can see the NPC right away and marks it to be saved.
 */
public final class Npc {

    private final String id;
    private final UUID owner;
    private final NpcHooks hooks;
    private final NpcEntity entity;
    private final List<String> lines = new ArrayList<>();
    private final Map<NpcSlot, ItemStack> equipment = new EnumMap<>(NpcSlot.class);
    private final NpcPhrases phrases = new NpcPhrases();
    private final List<NpcAction> actions = new ArrayList<>();
    private final Shop shop = new Shop();

    private Position position;
    private String name = "";
    private NpcSkin skin;
    private boolean mirrorSkin;
    private NpcPose pose = NpcPose.STANDING;
    private boolean lookAtPlayers = true;
    private HandMovement handMovement = HandMovement.OFF;
    private NpcGlow glow = NpcGlow.NONE;
    private double scale = 1.0;
    private String permission = "";
    private boolean chunkLoader;

    Npc(String id, UUID owner, Position position, NpcHooks hooks, Hologram nameplate, double viewDistance) {
        this.id = id;
        this.owner = owner;
        this.position = position;
        this.hooks = hooks;
        this.entity = new NpcEntity(this, nameplate, viewDistance);
    }

    public String id() {
        return id;
    }

    /**
     * The player who placed this NPC, or empty for NPCs made by admins.
     */
    public Optional<UUID> owner() {
        return Optional.ofNullable(owner);
    }

    public boolean isOwnedBy(Player player) {
        return owner != null && owner.equals(player.getUniqueId());
    }

    public Position position() {
        return position;
    }

    public void teleport(Location location) {
        Position from = position;
        position = Position.of(location);
        entity.respawn();
        hooks.moved(this, from);
        hooks.changed(this);
    }

    public String name() {
        return name;
    }

    public void setName(String name) {
        this.name = name == null ? "" : name;
        entity.updateNameplate();
        hooks.changed(this);
    }

    /**
     * The lines shown above the name, top first.
     */
    public List<String> lines() {
        return List.copyOf(lines);
    }

    public void setLines(List<String> values) {
        lines.clear();
        lines.addAll(values);
        entity.updateNameplate();
        hooks.changed(this);
    }

    public Optional<NpcSkin> skin() {
        return Optional.ofNullable(skin);
    }

    public void setSkin(NpcSkin skin) {
        this.skin = skin;
        entity.respawn();
        hooks.changed(this);
    }

    /**
     * When on, every player sees the NPC wearing their own skin.
     */
    public boolean mirrorSkin() {
        return mirrorSkin;
    }

    public void setMirrorSkin(boolean mirrorSkin) {
        this.mirrorSkin = mirrorSkin;
        entity.respawn();
        hooks.changed(this);
    }

    public NpcPose pose() {
        return pose;
    }

    public void setPose(NpcPose pose) {
        boolean seatChanged = (this.pose == NpcPose.SITTING) != (pose == NpcPose.SITTING);
        this.pose = pose;
        if (seatChanged) entity.respawn();
        else entity.updateMetadata();
        entity.updateNameplate();
        hooks.changed(this);
    }

    public boolean lookAtPlayers() {
        return lookAtPlayers;
    }

    public void setLookAtPlayers(boolean lookAtPlayers) {
        this.lookAtPlayers = lookAtPlayers;
        if (!lookAtPlayers) entity.resetLook();
        hooks.changed(this);
    }

    public HandMovement handMovement() {
        return handMovement;
    }

    public void setHandMovement(HandMovement handMovement) {
        this.handMovement = handMovement;
        hooks.changed(this);
    }

    public NpcGlow glow() {
        return glow;
    }

    public void setGlow(NpcGlow glow) {
        this.glow = glow;
        entity.updateMetadata();
        entity.updateTeam();
        hooks.changed(this);
    }

    public double scale() {
        return scale;
    }

    public void setScale(double scale) {
        this.scale = scale;
        entity.updateScale();
        entity.updateNameplate();
        hooks.changed(this);
    }

    public Map<NpcSlot, ItemStack> equipment() {
        Map<NpcSlot, ItemStack> copy = new EnumMap<>(NpcSlot.class);
        equipment.forEach((slot, item) -> copy.put(slot, item.clone()));
        return copy;
    }

    public Optional<ItemStack> equipment(NpcSlot slot) {
        ItemStack item = equipment.get(slot);
        return item == null ? Optional.empty() : Optional.of(item.clone());
    }

    /**
     * Puts a copy of the item in the slot, or empties it when the item is {@code null} or air.
     */
    public void setEquipment(NpcSlot slot, ItemStack item) {
        if (item == null || item.getType().isAir()) {
            equipment.remove(slot);
        } else {
            ItemStack copy = item.clone();
            copy.setAmount(1);
            equipment.put(slot, copy);
        }
        entity.updateEquipment();
        hooks.changed(this);
    }

    public NpcPhrases phrases() {
        return phrases;
    }

    public List<NpcAction> actions() {
        return List.copyOf(actions);
    }

    public void addAction(NpcAction action) {
        actions.add(action);
        hooks.changed(this);
    }

    public void removeAction(int index) {
        actions.remove(index);
        hooks.changed(this);
    }

    public void clearActions() {
        actions.clear();
        hooks.changed(this);
    }

    /**
     * The permission a player needs to interact, or an empty string for everyone.
     */
    public String permission() {
        return permission;
    }

    public void setPermission(String permission) {
        this.permission = permission == null ? "" : permission;
        hooks.changed(this);
    }

    public boolean chunkLoader() {
        return chunkLoader;
    }

    public void setChunkLoader(boolean chunkLoader) {
        this.chunkLoader = chunkLoader;
        hooks.moved(this, position);
        hooks.changed(this);
    }

    public Shop shop() {
        return shop;
    }

    /**
     * Saves changes made to mutable parts such as {@link #phrases()} or {@link #shop()}.
     */
    public void markChanged() {
        hooks.changed(this);
    }

    public boolean isShownTo(Player player) {
        return entity.isViewer(player.getUniqueId());
    }

    public void swingArm() {
        entity.swingArm();
    }

    NpcEntity entity() {
        return entity;
    }
}
