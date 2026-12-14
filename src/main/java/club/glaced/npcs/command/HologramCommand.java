package club.glaced.npcs.command;

import club.glaced.npcs.GlacedNPCs;
import club.glaced.npcs.Permissions;
import club.glaced.npcs.config.Lang;
import club.glaced.npcs.menu.admin.HologramListMenu;
import club.glaced.npcs.hologram.Hologram;
import club.glaced.npcs.util.Ids;
import club.glaced.npcs.util.Position;
import club.glaced.npcs.util.text.Placeholder;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.function.BiConsumer;

/**
 * {@code /hologram}: floating text and items. Write {@code item:diamond} as a line to show an item.
 */
public final class HologramCommand extends CommandTree {

    private static final String NONE = "none";
    private static final float MIN_SCALE = 0.1f;
    private static final float MAX_SCALE = 10f;
    private static final int DEFAULT_BACKGROUND = 0x40000000;
    private static final List<String> BACKGROUNDS = List.of(NONE, "default", "#80000000");
    private static final List<String> BOOLEANS = List.of("true", "false");

    public HologramCommand(GlacedNPCs plugin) {
        super(plugin, Permissions.COMMAND_HOLOGRAM, Lang.HELP_HOLOGRAM);
        register(Subcommand.builder("create").usage("<id> [text]", 1).playerOnly().executes(this::create));
        register(Subcommand.builder("help").executes(context -> sendHelp(context.sender(), "hologram")));
        register(Subcommand.builder("list").executes(this::list));
        register(hologramCommand("remove", "<id>", 0, false, List.of(), (context, hologram) -> {
            plugin.holograms().remove(hologram);
            plugin.messages().send(context.sender(), Lang.HOLOGRAM_REMOVED, Placeholder.of("hologram", hologram.id()));
        }));
        register(hologramCommand("tp", "<id>", 0, true, List.of(), (context, hologram) -> {
            Location location = hologram.position().toLocation();
            if (location != null) context.player().teleport(location);
        }));
        register(hologramCommand("movehere", "<id>", 0, true, List.of(), (context, hologram) -> {
            hologram.teleport(Position.of(context.player().getLocation()));
            saved(context, hologram);
        }));
        register(hologramCommand("addline", "<id> <text>", 1, false, List.of(), (context, hologram) -> {
            hologram.addLine(context.joined(1));
            saved(context, hologram);
        }));
        register(hologramCommand("setline", "<id> <line> <text>", 2, false, List.of(), (context, hologram) ->
                lineIndex(context, hologram.lines().size()).ifPresent(index -> {
                    hologram.setLine(index, context.joined(2));
                    saved(context, hologram);
                })));
        register(hologramCommand("insertline", "<id> <line> <text>", 2, false, List.of(), (context, hologram) ->
                lineIndex(context, hologram.lines().size()).ifPresent(index -> {
                    hologram.insertLine(index, context.joined(2));
                    saved(context, hologram);
                })));
        register(hologramCommand("removeline", "<id> <line>", 1, false, List.of(), (context, hologram) ->
                lineIndex(context, hologram.lines().size()).ifPresent(index -> {
                    hologram.removeLine(index);
                    saved(context, hologram);
                })));
        register(hologramCommand("scale", "<id> <0.1-10>", 1, false, List.of(), (context, hologram) ->
                parseScale(context.arg(1)).ifPresentOrElse(scale -> {
                    hologram.setStyle(hologram.style().withScale(scale));
                    saved(context, hologram);
                }, () -> plugin.messages().send(context.sender(), Lang.INVALID_NUMBER,
                        Placeholder.of("min", MIN_SCALE), Placeholder.of("max", MAX_SCALE)))));
        register(hologramCommand("background", "<id> <none|default|#AARRGGBB>", 1, false, BACKGROUNDS, (context, hologram) ->
                parseBackground(context.arg(1)).ifPresentOrElse(color -> {
                    hologram.setStyle(hologram.style().withBackground(color));
                    saved(context, hologram);
                }, () -> plugin.messages().send(context.sender(), Lang.INVALID_COLOR))));
        register(hologramCommand("shadow", "<id> <true|false>", 1, false, BOOLEANS, (context, hologram) -> {
            hologram.setStyle(hologram.style().withShadow(Boolean.parseBoolean(context.arg(1))));
            saved(context, hologram);
        }));
    }

    /**
     * A subcommand whose first argument is a hologram id; {@code options} completes the argument after it.
     */
    private Subcommand hologramCommand(String name, String usage, int extraArgs, boolean playerOnly, List<String> options,
                                       BiConsumer<CommandContext, Hologram> action) {
        Subcommand.Builder builder = Subcommand.builder(name).usage(usage, 1 + extraArgs)
                .complete((context, index) -> index == 0 ? hologramIds() : index == 1 ? options : List.of());
        if (playerOnly) builder.playerOnly();
        return builder.executes(context -> find(context).ifPresent(hologram -> action.accept(context, hologram)));
    }

    @Override
    protected void openMenu(Player player) {
        new HologramListMenu(plugin, player).open();
    }

    private void create(CommandContext context) {
        String id = context.arg(0).toLowerCase(Locale.ROOT);
        if (!Ids.isValid(id)) {
            plugin.messages().send(context.sender(), Lang.INVALID_ID);
            return;
        }
        if (plugin.holograms().get(id).isPresent()) {
            plugin.messages().send(context.sender(), Lang.HOLOGRAM_EXISTS, Placeholder.of("hologram", id));
            return;
        }
        String first = context.size() > 1 ? context.joined(1) : plugin.messages().raw(Lang.HOLOGRAM_DEFAULT_LINE.path());
        Location location = context.player().getEyeLocation();
        plugin.holograms().create(id, location, List.of(first));
        plugin.messages().send(context.sender(), Lang.HOLOGRAM_CREATED, Placeholder.of("hologram", id));
    }

    private void list(CommandContext context) {
        if (plugin.holograms().all().isEmpty()) {
            plugin.messages().send(context.sender(), Lang.HOLOGRAM_LIST_EMPTY);
            return;
        }
        plugin.messages().send(context.sender(), Lang.HOLOGRAM_LIST_HEADER, Placeholder.of("count", plugin.holograms().all().size()));
        for (Hologram hologram : plugin.holograms().all()) {
            context.sender().sendMessage(plugin.messages().format(Lang.HOLOGRAM_LIST_ENTRY,
                    Placeholder.of("hologram", hologram.id()),
                    Placeholder.of("world", hologram.position().world()),
                    Placeholder.of("lines", hologram.lines().size())));
        }
    }

    private Optional<Hologram> find(CommandContext context) {
        Optional<Hologram> hologram = plugin.holograms().get(context.arg(0));
        if (hologram.isEmpty()) {
            plugin.messages().send(context.sender(), Lang.HOLOGRAM_NOT_FOUND, Placeholder.of("hologram", context.arg(0)));
        }
        return hologram;
    }

    private void saved(CommandContext context, Hologram hologram) {
        plugin.holograms().save();
        plugin.messages().send(context.sender(), Lang.HOLOGRAM_UPDATED, Placeholder.of("hologram", hologram.id()));
    }

    private OptionalInt lineIndex(CommandContext context, int size) {
        try {
            int index = Integer.parseInt(context.arg(1)) - 1;
            if (index >= 0 && index < size) return OptionalInt.of(index);
        } catch (NumberFormatException ignored) {
            // falls through to the error below
        }
        plugin.messages().send(context.sender(), Lang.INVALID_LINE, Placeholder.of("max", size));
        return OptionalInt.empty();
    }

    private List<String> hologramIds() {
        return plugin.holograms().all().stream().map(Hologram::id).toList();
    }

    private static Optional<Float> parseScale(String input) {
        try {
            float scale = Float.parseFloat(input);
            return scale >= MIN_SCALE && scale <= MAX_SCALE ? Optional.of(scale) : Optional.empty();
        } catch (NumberFormatException exception) {
            return Optional.empty();
        }
    }

    private static Optional<Integer> parseBackground(String input) {
        if (input.equalsIgnoreCase(NONE)) return Optional.of(0);
        if (input.equalsIgnoreCase("default")) return Optional.of(DEFAULT_BACKGROUND);
        String digits = input.startsWith("#") ? input.substring(1) : input;
        if (digits.length() != 8) return Optional.empty();
        try {
            return Optional.of((int) Long.parseLong(digits, 16));
        } catch (NumberFormatException exception) {
            return Optional.empty();
        }
    }
}
