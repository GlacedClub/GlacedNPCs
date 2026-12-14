package club.glaced.npcs.npc.owner;

import club.glaced.npcs.GlacedNPCs;
import club.glaced.npcs.api.event.NpcPlaceEvent;
import club.glaced.npcs.config.Lang;
import club.glaced.npcs.npc.Npc;
import club.glaced.npcs.util.Ids;
import club.glaced.npcs.util.Sounds;
import club.glaced.npcs.util.text.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

/**
 * Places a player NPC where the generator item is used, facing the player.
 */
public final class GeneratorListener implements Listener {

    private static final String ID_PREFIX = "p-";
    private static final double BLOCK_CENTER = 0.5;

    private final GlacedNPCs plugin;

    public GeneratorListener(GlacedNPCs plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onUse(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND || event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        ItemStack item = event.getItem();
        OwnershipService ownership = plugin.ownership();
        if (!ownership.generator().isGenerator(item)) return;
        event.setCancelled(true);

        Player player = event.getPlayer();
        Block clicked = event.getClickedBlock();
        if (clicked == null) return;
        Location location = standingSpot(clicked.getRelative(event.getBlockFace()), player);

        OwnershipService.Placement placement = ownership.check(player, location);
        if (placement != OwnershipService.Placement.ALLOWED) {
            deny(player, placement);
            return;
        }
        NpcPlaceEvent placeEvent = new NpcPlaceEvent(player, location);
        Bukkit.getPluginManager().callEvent(placeEvent);
        if (placeEvent.isCancelled()) return;

        Npc npc = plugin.npcs().create(uniqueId(), location, player.getUniqueId());
        npc.setName(Placeholder.apply(plugin.settings().npcs().defaultName(), Placeholder.of("name", player.getName())));
        if (player.getGameMode() != GameMode.CREATIVE) item.setAmount(item.getAmount() - 1);
        plugin.skins().byName(player.getName()).thenAccept(skin -> skin.ifPresent(npc::setSkin));
        plugin.messages().send(player, Lang.GENERATOR_PLACED,
                Placeholder.of("count", ownership.owned(player)), Placeholder.of("limit", ownership.limit(player)));
        Sounds.play(player, Sounds.SUCCESS);
    }

    private void deny(Player player, OwnershipService.Placement placement) {
        Lang message = switch (placement) {
            case DISABLED -> Lang.GENERATOR_DISABLED;
            case NO_PERMISSION -> Lang.NO_PERMISSION;
            case WORLD -> Lang.GENERATOR_WORLD;
            case LIMIT -> Lang.GENERATOR_LIMIT;
            case REGION -> Lang.GENERATOR_REGION;
            case ALLOWED -> throw new IllegalArgumentException("Placement is allowed");
        };
        plugin.messages().send(player, message, Placeholder.of("limit", plugin.ownership().limit(player)));
        Sounds.play(player, Sounds.ERROR);
    }

    private String uniqueId() {
        String id;
        do {
            id = Ids.random(ID_PREFIX);
        } while (plugin.npcs().get(id).isPresent());
        return id;
    }

    private static Location standingSpot(Block block, Player player) {
        Location location = block.getLocation().add(BLOCK_CENTER, 0, BLOCK_CENTER);
        location.setDirection(player.getLocation().toVector().subtract(location.toVector()));
        location.setPitch(0);
        return location;
    }
}
