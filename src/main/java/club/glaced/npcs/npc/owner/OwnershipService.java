package club.glaced.npcs.npc.owner;

import club.glaced.npcs.GlacedNPCs;
import club.glaced.npcs.Permissions;
import club.glaced.npcs.config.Lang;
import club.glaced.npcs.config.Settings;
import club.glaced.npcs.npc.Npc;
import club.glaced.npcs.npc.owner.protection.RegionHook;
import club.glaced.npcs.npc.owner.protection.RegionHooks;
import club.glaced.npcs.util.text.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Optional;

/**
 * The rules for NPCs owned by players: who can edit them, how many and where they can be placed.
 */
public final class OwnershipService {

    private final GlacedNPCs plugin;
    private final GeneratorItem generator;
    private Optional<RegionHook> regions = Optional.empty();

    public OwnershipService(GlacedNPCs plugin, GeneratorItem generator) {
        this.plugin = plugin;
        this.generator = generator;
    }

    /**
     * Looks for a region plugin and returns its name, once every plugin is enabled.
     */
    public Optional<String> hookRegions() {
        regions = RegionHooks.detect();
        return regions.map(RegionHook::name);
    }

    public Settings.PlayerNpcs settings() {
        return plugin.settings().playerNpcs();
    }

    public GeneratorItem generator() {
        return generator;
    }

    public ItemStack createGenerator(int amount) {
        return generator.create(plugin.messages(), settings(), amount);
    }

    public boolean canEdit(Player player, Npc npc) {
        return npc.isOwnedBy(player) || player.hasPermission(Permissions.ADMIN);
    }

    public int limit(Player player) {
        return Permissions.limit(player, settings().defaultLimit());
    }

    public int owned(Player player) {
        return plugin.npcs().ownedBy(player.getUniqueId()).size();
    }

    /**
     * Why the player cannot place an NPC here, or {@link Placement#ALLOWED}.
     */
    public Placement check(Player player, Location location) {
        Settings.PlayerNpcs settings = settings();
        if (!settings.enabled()) return Placement.DISABLED;
        if (!player.hasPermission(Permissions.GENERATOR)) return Placement.NO_PERMISSION;
        if (!settings.allowsWorld(location.getWorld().getName())) return Placement.WORLD;
        if (!player.hasPermission(Permissions.BYPASS_LIMIT) && owned(player) >= limit(player)) return Placement.LIMIT;
        if (settings.requireRegion() && !player.hasPermission(Permissions.BYPASS_REGION)) {
            boolean allowed = regions.map(hook -> hook.canPlace(player, location, settings.requireOwner())).orElse(false);
            if (!allowed) return Placement.REGION;
        }
        return Placement.ALLOWED;
    }

    /**
     * Removes an NPC and, for player NPCs, gives the generator back to its owner when they are online.
     */
    public void remove(Npc npc, CommandSender actor) {
        plugin.npcs().remove(npc);
        plugin.messages().send(actor, Lang.NPC_REMOVED, Placeholder.of("npc", npc.id()));
        if (npc.owner().isEmpty() || !settings().returnItem()) return;
        Player owner = Bukkit.getPlayer(npc.owner().get());
        if (owner == null) return;
        owner.getInventory().addItem(createGenerator(1))
                .values().forEach(left -> owner.getWorld().dropItemNaturally(owner.getLocation(), left));
    }

    public enum Placement {
        ALLOWED,
        DISABLED,
        NO_PERMISSION,
        WORLD,
        LIMIT,
        REGION
    }
}
