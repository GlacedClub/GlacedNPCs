package club.glaced.npcs.command;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Arrays;

/**
 * The sender and the arguments of a subcommand, without the subcommand name itself.
 */
public record CommandContext(CommandSender sender, String[] args) {

    public Player player() {
        return (Player) sender;
    }

    public String arg(int index) {
        return args[index];
    }

    public int size() {
        return args.length;
    }

    /**
     * Every argument from {@code from} to the end, joined with spaces.
     */
    public String joined(int from) {
        return String.join(" ", Arrays.copyOfRange(args, from, args.length));
    }
}
