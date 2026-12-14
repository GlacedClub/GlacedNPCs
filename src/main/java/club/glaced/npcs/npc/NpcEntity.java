package club.glaced.npcs.npc;

import club.glaced.npcs.hologram.Hologram;
import club.glaced.npcs.packet.EntityMetadata;
import club.glaced.npcs.packet.PacketItems;
import club.glaced.npcs.packet.Packets;
import club.glaced.npcs.util.Position;
import club.glaced.npcs.view.Viewable;
import com.github.retrooper.packetevents.protocol.attribute.Attributes;
import com.github.retrooper.packetevents.protocol.entity.data.EntityData;
import com.github.retrooper.packetevents.protocol.entity.type.EntityTypes;
import com.github.retrooper.packetevents.protocol.player.Equipment;
import com.github.retrooper.packetevents.protocol.player.GameMode;
import com.github.retrooper.packetevents.protocol.player.TextureProperty;
import com.github.retrooper.packetevents.protocol.player.UserProfile;
import com.github.retrooper.packetevents.util.Vector3d;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerDestroyEntities;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityAnimation;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityEquipment;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityHeadLook;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityMetadata;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityRotation;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerPlayerInfoRemove;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerPlayerInfoUpdate;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerSetPassengers;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerSpawnEntity;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerTeams;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerUpdateAttributes;
import io.github.retrooper.packetevents.util.SpigotReflectionUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/**
 * The packets behind an {@link Npc}: what each viewer's client has been told about it.
 */
final class NpcEntity implements Viewable {

    private static final String PROFILE_PREFIX = "GNPC-";
    private static final String TEAM_PREFIX = "gnpc";
    private static final double SEAT_OFFSET = -0.15;
    private static final double EYE_HEIGHT = 1.62;
    private static final double CROUCHING_EYE_HEIGHT = 1.27;
    private static final double NAMEPLATE_GAP = 0.05;

    private final Npc npc;
    private final Hologram nameplate;
    private final double viewDistance;
    private final int entityId = Packets.nextEntityId();
    private final int seatId = Packets.nextEntityId();
    private final UUID profileId = UUID.randomUUID();
    private final String profileName = PROFILE_PREFIX + Integer.toHexString(entityId);
    private final String teamName = TEAM_PREFIX + Integer.toHexString(entityId);
    private final Set<UUID> viewers = ConcurrentHashMap.newKeySet();
    private final Set<UUID> watching = ConcurrentHashMap.newKeySet();

    NpcEntity(Npc npc, Hologram nameplate, double viewDistance) {
        this.npc = npc;
        this.nameplate = nameplate;
        this.viewDistance = viewDistance;
    }

    int entityId() {
        return entityId;
    }

    Hologram nameplate() {
        return nameplate;
    }

    @Override
    public Position position() {
        return npc.position();
    }

    @Override
    public double viewDistance() {
        return viewDistance;
    }

    @Override
    public boolean isViewer(UUID player) {
        return viewers.contains(player);
    }

    Set<UUID> viewers() {
        return Set.copyOf(viewers);
    }

    @Override
    public void show(Player player) {
        Position at = npc.position();
        Packets.send(player, playerInfo(player));
        Packets.send(player, team(WrapperPlayServerTeams.TeamMode.CREATE));
        Packets.send(player, new WrapperPlayServerSpawnEntity(entityId, Optional.of(profileId), EntityTypes.PLAYER,
                new Vector3d(at.x(), at.y(), at.z()), at.pitch(), at.yaw(), at.yaw(), 0, Optional.empty()));
        Packets.send(player, new WrapperPlayServerEntityHeadLook(entityId, at.yaw()));
        Packets.send(player, new WrapperPlayServerEntityMetadata(entityId, metadata()));
        Packets.send(player, equipmentPacket());
        if (npc.scale() != 1.0) Packets.send(player, scalePacket());
        if (npc.pose() == NpcPose.SITTING) sendSeat(player, at);
        viewers.add(player.getUniqueId());
        nameplate.show(player);
    }

    @Override
    public void hide(Player player) {
        if (!viewers.remove(player.getUniqueId())) return;
        watching.remove(player.getUniqueId());
        Packets.send(player, new WrapperPlayServerDestroyEntities(entityId, seatId));
        Packets.send(player, new WrapperPlayServerPlayerInfoRemove(profileId));
        Packets.send(player, team(WrapperPlayServerTeams.TeamMode.REMOVE));
        nameplate.hide(player);
    }

    @Override
    public void forget(UUID player) {
        viewers.remove(player);
        watching.remove(player);
        nameplate.forget(player);
    }

    void hideAll() {
        forEachViewer(this::hide);
    }

    void respawn() {
        List<Player> current = onlineViewers();
        current.forEach(this::hide);
        updateNameplate();
        current.forEach(this::show);
    }

    void updateMetadata() {
        forEachViewer(player -> Packets.send(player, new WrapperPlayServerEntityMetadata(entityId, metadata())));
    }

    void updateTeam() {
        forEachViewer(player -> Packets.send(player, team(WrapperPlayServerTeams.TeamMode.UPDATE)));
    }

    void updateEquipment() {
        forEachViewer(player -> Packets.send(player, equipmentPacket()));
    }

    void updateScale() {
        forEachViewer(player -> Packets.send(player, scalePacket()));
    }

    void updateNameplate() {
        List<String> content = new ArrayList<>(npc.lines());
        if (!npc.name().isBlank()) content.add(npc.name());
        Position at = npc.position();
        nameplate.teleport(at.add(0, npc.pose().nameHeight() * npc.scale() + NAMEPLATE_GAP, 0));
        if (!content.equals(nameplate.lines())) nameplate.setLines(content);
    }

    void swingArm() {
        forEachViewer(player -> Packets.send(player, new WrapperPlayServerEntityAnimation(entityId,
                WrapperPlayServerEntityAnimation.EntityAnimationType.SWING_MAIN_ARM)));
    }

    /**
     * Turns the head toward the player, or back to the saved rotation once the player walks away.
     */
    void look(Player player, double lookDistance) {
        Position at = npc.position();
        Location eyes = player.getEyeLocation();
        boolean inRange = npc.lookAtPlayers() && npc.pose().canLook()
                && at.isIn(eyes.getWorld()) && at.distanceSquared(eyes) <= lookDistance * lookDistance;
        if (inRange) {
            double eyeY = at.y() + eyeHeight() * npc.scale();
            double dx = eyes.getX() - at.x();
            double dy = eyes.getY() - eyeY;
            double dz = eyes.getZ() - at.z();
            float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
            float pitch = (float) -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
            sendRotation(player, yaw, pitch);
            watching.add(player.getUniqueId());
        } else if (watching.remove(player.getUniqueId())) {
            sendRotation(player, at.yaw(), at.pitch());
        }
    }

    void resetLook() {
        Position at = npc.position();
        for (UUID viewer : Set.copyOf(watching)) {
            Player player = Bukkit.getPlayer(viewer);
            if (player != null) sendRotation(player, at.yaw(), at.pitch());
        }
        watching.clear();
    }

    private double eyeHeight() {
        return npc.pose() == NpcPose.CROUCHING ? CROUCHING_EYE_HEIGHT : EYE_HEIGHT;
    }

    private void sendRotation(Player player, float yaw, float pitch) {
        Packets.send(player, new WrapperPlayServerEntityHeadLook(entityId, yaw));
        Packets.send(player, new WrapperPlayServerEntityRotation(entityId, yaw, pitch, true));
    }

    private void sendSeat(Player player, Position at) {
        Packets.send(player, new WrapperPlayServerSpawnEntity(seatId, Optional.of(UUID.randomUUID()), EntityTypes.TEXT_DISPLAY,
                new Vector3d(at.x(), at.y() + SEAT_OFFSET, at.z()), 0f, at.yaw(), at.yaw(), 0, Optional.empty()));
        Packets.send(player, new WrapperPlayServerSetPassengers(seatId, new int[]{entityId}));
    }

    private WrapperPlayServerPlayerInfoUpdate playerInfo(Player viewer) {
        UserProfile profile = new UserProfile(profileId, profileName, textures(viewer));
        WrapperPlayServerPlayerInfoUpdate.PlayerInfo info = new WrapperPlayServerPlayerInfoUpdate.PlayerInfo(
                profile, false, 0, GameMode.SURVIVAL, null, null);
        return new WrapperPlayServerPlayerInfoUpdate(EnumSet.of(
                WrapperPlayServerPlayerInfoUpdate.Action.ADD_PLAYER,
                WrapperPlayServerPlayerInfoUpdate.Action.UPDATE_LISTED), info);
    }

    private List<TextureProperty> textures(Player viewer) {
        if (npc.mirrorSkin()) return SpigotReflectionUtil.getUserProfile(viewer);
        return npc.skin().map(NpcSkin::properties).orElse(List.of());
    }

    private WrapperPlayServerTeams team(WrapperPlayServerTeams.TeamMode mode) {
        if (mode == WrapperPlayServerTeams.TeamMode.REMOVE) {
            return new WrapperPlayServerTeams(teamName, mode, (WrapperPlayServerTeams.ScoreBoardTeamInfo) null);
        }
        WrapperPlayServerTeams.ScoreBoardTeamInfo info = new WrapperPlayServerTeams.ScoreBoardTeamInfo(
                Component.empty(), Component.empty(), Component.empty(),
                WrapperPlayServerTeams.NameTagVisibility.NEVER,
                WrapperPlayServerTeams.CollisionRule.NEVER,
                npc.glow().color(),
                WrapperPlayServerTeams.OptionData.NONE);
        return mode == WrapperPlayServerTeams.TeamMode.CREATE
                ? new WrapperPlayServerTeams(teamName, mode, info, profileName)
                : new WrapperPlayServerTeams(teamName, mode, info);
    }

    private List<EntityData<?>> metadata() {
        byte flags = 0;
        if (npc.pose() == NpcPose.CROUCHING) flags |= EntityMetadata.FLAG_CROUCHING;
        if (npc.pose() == NpcPose.SWIMMING) flags |= EntityMetadata.FLAG_SWIMMING;
        if (npc.glow().enabled()) flags |= EntityMetadata.FLAG_GLOWING;
        return List.of(
                EntityMetadata.flags(flags),
                EntityMetadata.pose(npc.pose().entityPose()),
                EntityMetadata.allSkinLayers());
    }

    private WrapperPlayServerEntityEquipment equipmentPacket() {
        List<Equipment> equipment = new ArrayList<>();
        for (NpcSlot slot : NpcSlot.values()) {
            equipment.add(new Equipment(slot.packetSlot(), PacketItems.of(npc.equipment(slot).orElse(null))));
        }
        return new WrapperPlayServerEntityEquipment(entityId, equipment);
    }

    private WrapperPlayServerUpdateAttributes scalePacket() {
        return new WrapperPlayServerUpdateAttributes(entityId, List.of(
                new WrapperPlayServerUpdateAttributes.Property(Attributes.SCALE, npc.scale(), List.of())));
    }

    private void forEachViewer(Consumer<Player> action) {
        onlineViewers().forEach(action);
    }

    private List<Player> onlineViewers() {
        List<Player> players = new ArrayList<>();
        for (UUID viewer : viewers) {
            Player player = Bukkit.getPlayer(viewer);
            if (player != null) players.add(player);
            else forget(viewer);
        }
        return players;
    }
}
