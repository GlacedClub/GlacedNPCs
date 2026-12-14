package club.glaced.npcs.npc.interaction;

import club.glaced.npcs.GlacedNPCs;
import club.glaced.npcs.action.ActionContext;
import club.glaced.npcs.action.ClickType;
import club.glaced.npcs.action.NpcAction;
import club.glaced.npcs.api.event.NpcInteractEvent;
import club.glaced.npcs.config.Lang;
import club.glaced.npcs.menu.editor.NpcEditorMenu;
import club.glaced.npcs.menu.shop.ShopMenu;
import club.glaced.npcs.npc.HandMovement;
import club.glaced.npcs.npc.Npc;
import club.glaced.npcs.util.Cooldowns;
import club.glaced.npcs.util.text.Placeholder;
import club.glaced.npcs.util.text.PlaceholderHook;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

/**
 * What happens, in order, when a player clicks an NPC.
 */
public final class NpcInteractionHandler {

    private final GlacedNPCs plugin;
    private Cooldowns cooldowns;

    public NpcInteractionHandler(GlacedNPCs plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        this.cooldowns = new Cooldowns(plugin.settings().npcs().clickCooldownMillis());
    }

    public void handle(Player player, Npc npc, ClickType click) {
        if (plugin.npcs().get(npc.id()).orElse(null) != npc) return;
        if (!cooldowns.tryAcquire(player.getUniqueId(), npc.id())) return;

        if (click == ClickType.RIGHT && player.isSneaking() && plugin.settings().npcs().shiftClickEditor()
                && plugin.ownership().canEdit(player, npc)) {
            new NpcEditorMenu(plugin, player, npc).open();
            return;
        }
        if (!npc.permission().isEmpty() && !player.hasPermission(npc.permission())) {
            plugin.messages().send(player, Lang.NPC_NO_PERMISSION);
            return;
        }

        NpcInteractEvent event = new NpcInteractEvent(player, npc, click);
        Bukkit.getPluginManager().callEvent(event);
        if (event.isCancelled()) return;

        if (npc.handMovement() == HandMovement.ON_INTERACT) npc.swingArm();
        npc.phrases().next(player.getUniqueId()).ifPresent(phrase -> player.sendMessage(plugin.messages().format(Lang.NPC_PHRASE,
                Placeholder.of("npc", npc.name().isBlank() ? npc.id() : npc.name()),
                Placeholder.of("phrase", PlaceholderHook.apply(player, phrase)))));

        ActionContext context = new ActionContext(plugin, player, npc);
        for (NpcAction action : npc.actions()) {
            if (action.click().matches(click)) action.run(context);
        }
        if (click == ClickType.RIGHT && npc.shop().enabled() && plugin.shops().available()) {
            new ShopMenu(plugin, player, npc).open();
        }
    }

    public void forget(Player player) {
        cooldowns.forget(player.getUniqueId());
        plugin.npcs().all().forEach(npc -> npc.phrases().forget(player.getUniqueId()));
    }
}
