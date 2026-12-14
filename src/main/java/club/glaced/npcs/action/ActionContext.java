package club.glaced.npcs.action;

import club.glaced.npcs.npc.Npc;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

/**
 * Who clicked which NPC, passed to every action.
 */
public record ActionContext(Plugin plugin, Player player, Npc npc) {
}
