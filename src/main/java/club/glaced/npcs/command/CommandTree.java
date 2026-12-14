package club.glaced.npcs.command;

import club.glaced.npcs.GlacedNPCs;
import club.glaced.npcs.config.Lang;
import club.glaced.npcs.util.text.Placeholder;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.bukkit.util.StringUtil;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * A root command that dispatches to its {@link Subcommand}s and completes them.
 */
public abstract class CommandTree implements TabExecutor {

    protected final GlacedNPCs plugin;
    private final String permission;
    private final Lang help;
    private final Map<String, Subcommand> subcommands = new LinkedHashMap<>();

    protected CommandTree(GlacedNPCs plugin, String permission, Lang help) {
        this.plugin = plugin;
        this.permission = permission;
        this.help = help;
    }

    protected void register(Subcommand subcommand) {
        subcommands.put(subcommand.name(), subcommand);
    }

    /**
     * Opens the menu a player gets by running the command without arguments.
     */
    protected abstract void openMenu(Player player);

    protected void sendHelp(CommandSender sender, String label) {
        plugin.messages().sendLines(sender, help, Placeholder.of("label", label));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission(permission)) {
            plugin.messages().send(sender, Lang.NO_PERMISSION);
            return true;
        }
        if (args.length == 0 && sender instanceof Player player) {
            openMenu(player);
            return true;
        }
        Subcommand subcommand = args.length == 0 ? null : subcommands.get(args[0].toLowerCase(Locale.ROOT));
        if (subcommand == null) {
            sendHelp(sender, label);
            return true;
        }
        if (subcommand.playerOnly() && !(sender instanceof Player)) {
            plugin.messages().send(sender, Lang.PLAYERS_ONLY);
            return true;
        }
        CommandContext context = new CommandContext(sender, Arrays.copyOfRange(args, 1, args.length));
        if (context.size() < subcommand.minArgs()) {
            plugin.messages().send(sender, Lang.USAGE, Placeholder.of("usage",
                    "/" + label + " " + subcommand.name() + " " + subcommand.usage()));
            return true;
        }
        subcommand.executor().accept(context);
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission(permission)) return List.of();
        if (args.length == 1) return filter(new ArrayList<>(subcommands.keySet()), args[0]);
        Subcommand subcommand = subcommands.get(args[0].toLowerCase(Locale.ROOT));
        if (subcommand == null) return List.of();
        CommandContext context = new CommandContext(sender, Arrays.copyOfRange(args, 1, args.length));
        return filter(subcommand.completer().apply(context, context.size() - 1), args[args.length - 1]);
    }

    protected static List<String> filter(List<String> options, String typed) {
        return StringUtil.copyPartialMatches(typed, options, new ArrayList<>());
    }
}
