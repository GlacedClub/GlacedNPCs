package club.glaced.npcs.command;

import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Consumer;

/**
 * One subcommand, such as {@code /npc create}.
 *
 * @param usage     the arguments shown when too few are given, such as {@code <id> [skin]}
 * @param minArgs   how many arguments are required
 * @param completer suggestions for the argument at the given index
 */
public record Subcommand(
        String name,
        String usage,
        int minArgs,
        boolean playerOnly,
        Consumer<CommandContext> executor,
        BiFunction<CommandContext, Integer, List<String>> completer
) {

    public static Builder builder(String name) {
        return new Builder(name);
    }

    public static final class Builder {

        private final String name;
        private String usage = "";
        private int minArgs;
        private boolean playerOnly;
        private BiFunction<CommandContext, Integer, List<String>> completer = (context, index) -> List.of();

        private Builder(String name) {
            this.name = name;
        }

        public Builder usage(String usage, int minArgs) {
            this.usage = usage;
            this.minArgs = minArgs;
            return this;
        }

        public Builder playerOnly() {
            this.playerOnly = true;
            return this;
        }

        public Builder complete(BiFunction<CommandContext, Integer, List<String>> completer) {
            this.completer = completer;
            return this;
        }

        public Subcommand executes(Consumer<CommandContext> executor) {
            return new Subcommand(name, usage, minArgs, playerOnly, executor, completer);
        }
    }
}
