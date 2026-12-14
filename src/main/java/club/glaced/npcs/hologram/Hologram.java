package club.glaced.npcs.hologram;

import club.glaced.npcs.packet.EntityMetadata;
import club.glaced.npcs.packet.PacketItems;
import club.glaced.npcs.packet.Packets;
import club.glaced.npcs.util.Position;
import club.glaced.npcs.util.text.PlaceholderHook;
import club.glaced.npcs.util.text.Text;
import club.glaced.npcs.view.Viewable;
import com.github.retrooper.packetevents.protocol.entity.data.EntityData;
import com.github.retrooper.packetevents.protocol.entity.type.EntityType;
import com.github.retrooper.packetevents.protocol.entity.type.EntityTypes;
import com.github.retrooper.packetevents.util.Vector3d;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerDestroyEntities;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityMetadata;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityTeleport;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerSpawnEntity;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Floating lines of text and items, made of display entities that exist only on the clients.
 */
public final class Hologram implements Viewable {

    private static final float ITEM_SCALE = 0.5f;

    private final String id;
    private final Anchor anchor;
    private final List<HologramLine> lines = new ArrayList<>();
    private final Map<UUID, String[]> viewers = new ConcurrentHashMap<>();
    private Position position;
    private HologramStyle style;
    private int[] entityIds = new int[0];

    public Hologram(String id, Position position, Anchor anchor, HologramStyle style, List<String> lines) {
        this.id = id;
        this.position = position;
        this.anchor = anchor;
        this.style = style;
        setLines(lines);
    }

    public String id() {
        return id;
    }

    @Override
    public Position position() {
        return position;
    }

    public HologramStyle style() {
        return style;
    }

    @Override
    public double viewDistance() {
        return style.viewDistance();
    }

    public List<String> lines() {
        return lines.stream().map(HologramLine::raw).toList();
    }

    /**
     * Replaces every line. Only the changed text is sent when the shape of the hologram stays the same.
     */
    public void setLines(List<String> raw) {
        List<HologramLine> parsed = raw.stream().map(HologramLine::parse).toList();
        boolean sameShape = parsed.size() == lines.size() && sameTypes(parsed);
        lines.clear();
        lines.addAll(parsed);
        if (sameShape) {
            refresh(true);
        } else {
            respawn();
        }
    }

    public void setLine(int index, String raw) {
        List<String> updated = new ArrayList<>(lines());
        updated.set(index, raw);
        setLines(updated);
    }

    public void addLine(String raw) {
        List<String> updated = new ArrayList<>(lines());
        updated.add(raw);
        setLines(updated);
    }

    public void insertLine(int index, String raw) {
        List<String> updated = new ArrayList<>(lines());
        updated.add(index, raw);
        setLines(updated);
    }

    public void removeLine(int index) {
        List<String> updated = new ArrayList<>(lines());
        updated.remove(index);
        setLines(updated);
    }

    public void setStyle(HologramStyle style) {
        this.style = style;
        respawn();
    }

    public void teleport(Position target) {
        boolean sameWorld = target.world().equals(position.world());
        this.position = target;
        if (!sameWorld) {
            hideAll();
            return;
        }
        double[] heights = lineHeights();
        for (UUID viewer : viewers.keySet()) {
            Player player = Bukkit.getPlayer(viewer);
            if (player == null) continue;
            for (int index = 0; index < entityIds.length; index++) {
                Packets.send(player, new WrapperPlayServerEntityTeleport(entityIds[index],
                        new Vector3d(target.x(), heights[index], target.z()), 0f, 0f, false));
            }
        }
    }

    @Override
    public boolean isViewer(UUID player) {
        return viewers.containsKey(player);
    }

    public Set<UUID> viewers() {
        return Set.copyOf(viewers.keySet());
    }

    @Override
    public void show(Player player) {
        double[] heights = lineHeights();
        String[] sent = new String[lines.size()];
        for (int index = 0; index < lines.size(); index++) {
            HologramLine line = lines.get(index);
            EntityType type = line instanceof HologramLine.Item ? EntityTypes.ITEM_DISPLAY : EntityTypes.TEXT_DISPLAY;
            Packets.send(player, new WrapperPlayServerSpawnEntity(entityIds[index], Optional.of(UUID.randomUUID()), type,
                    new Vector3d(position.x(), heights[index], position.z()), 0f, 0f, 0f, 0, Optional.empty()));
            sent[index] = resolve(line, player);
            Packets.send(player, new WrapperPlayServerEntityMetadata(entityIds[index], spawnMetadata(line, sent[index])));
        }
        viewers.put(player.getUniqueId(), sent);
    }

    @Override
    public void hide(Player player) {
        if (viewers.remove(player.getUniqueId()) != null && entityIds.length > 0) {
            Packets.send(player, new WrapperPlayServerDestroyEntities(entityIds));
        }
    }

    @Override
    public void forget(UUID player) {
        viewers.remove(player);
    }

    public void hideAll() {
        for (UUID viewer : viewers()) {
            Player player = Bukkit.getPlayer(viewer);
            if (player != null) hide(player);
            else forget(viewer);
        }
    }

    /**
     * Sends the text lines whose placeholders now resolve to something different for each viewer.
     */
    public void refresh() {
        refresh(false);
    }

    public boolean hasPlaceholders() {
        return lines.stream().anyMatch(line -> line instanceof HologramLine.Text && PlaceholderHook.isDynamic(line.raw()));
    }

    private void refresh(boolean force) {
        for (Map.Entry<UUID, String[]> entry : viewers.entrySet()) {
            Player player = Bukkit.getPlayer(entry.getKey());
            if (player == null) continue;
            String[] sent = entry.getValue();
            for (int index = 0; index < lines.size() && index < sent.length; index++) {
                HologramLine line = lines.get(index);
                String resolved = resolve(line, player);
                if (!force && resolved.equals(sent[index])) continue;
                sent[index] = resolved;
                Packets.send(player, new WrapperPlayServerEntityMetadata(entityIds[index], contentMetadata(line, resolved)));
            }
        }
    }

    private void respawn() {
        List<Player> current = new ArrayList<>();
        for (UUID viewer : viewers()) {
            Player player = Bukkit.getPlayer(viewer);
            if (player != null) current.add(player);
        }
        hideAll();
        entityIds = new int[lines.size()];
        for (int index = 0; index < entityIds.length; index++) entityIds[index] = Packets.nextEntityId();
        current.forEach(this::show);
    }

    private double[] lineHeights() {
        double[] heights = new double[lines.size()];
        double cursor = position.y();
        if (anchor == Anchor.BOTTOM) {
            for (int index = lines.size() - 1; index >= 0; index--) {
                heights[index] = cursor;
                cursor += style.lineHeight(lines.get(index));
            }
        } else {
            for (int index = 0; index < lines.size(); index++) {
                cursor -= style.lineHeight(lines.get(index));
                heights[index] = cursor;
            }
        }
        return heights;
    }

    private boolean sameTypes(List<HologramLine> other) {
        for (int index = 0; index < other.size(); index++) {
            if (other.get(index).getClass() != lines.get(index).getClass()) return false;
            if (other.get(index) instanceof HologramLine.Item && !other.get(index).equals(lines.get(index))) return false;
        }
        return true;
    }

    private String resolve(HologramLine line, Player viewer) {
        return line instanceof HologramLine.Text ? PlaceholderHook.apply(viewer, line.raw()) : line.raw();
    }

    private List<EntityData<?>> spawnMetadata(HologramLine line, String resolved) {
        List<EntityData<?>> data = new ArrayList<>();
        data.add(EntityMetadata.billboard(EntityMetadata.BILLBOARD_CENTER));
        if (line instanceof HologramLine.Item) {
            data.add(EntityMetadata.displayScale(style.scale() * ITEM_SCALE));
            data.add(EntityMetadata.itemContext(EntityMetadata.ITEM_CONTEXT_GUI));
        } else {
            data.add(EntityMetadata.displayScale(style.scale()));
            data.add(EntityMetadata.lineWidth());
            data.add(EntityMetadata.background(style.background()));
            data.add(EntityMetadata.textFlags(style.shadow() ? EntityMetadata.TEXT_SHADOW : 0));
        }
        data.addAll(contentMetadata(line, resolved));
        return data;
    }

    private List<EntityData<?>> contentMetadata(HologramLine line, String resolved) {
        if (line instanceof HologramLine.Item item) {
            return List.of(EntityMetadata.item(PacketItems.of(new ItemStack(item.material()))));
        }
        return List.of(EntityMetadata.text(Text.component(resolved)));
    }

    /**
     * Which end of the hologram stays at its position: the top line, or the bottom line for name plates.
     */
    public enum Anchor {
        TOP,
        BOTTOM
    }
}
