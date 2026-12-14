package club.glaced.npcs.command;

import club.glaced.npcs.GlacedNPCs;
import club.glaced.npcs.Permissions;
import club.glaced.npcs.action.ActionType;
import club.glaced.npcs.action.ClickType;
import club.glaced.npcs.action.NpcAction;
import club.glaced.npcs.action.NpcActions;
import club.glaced.npcs.config.Lang;
import club.glaced.npcs.menu.admin.NpcListMenu;
import club.glaced.npcs.menu.editor.NpcEditorMenu;
import club.glaced.npcs.npc.HandMovement;
import club.glaced.npcs.npc.Npc;
import club.glaced.npcs.npc.NpcGlow;
import club.glaced.npcs.npc.NpcPhrases;
import club.glaced.npcs.npc.NpcPose;
import club.glaced.npcs.util.Ids;
import club.glaced.npcs.util.text.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;

/**
 * {@code /npc}: everything admins can do to NPCs. Most settings can also be changed from the editor menu.
 */
public final class NpcCommand extends CommandTree {

    private static final String NONE = "none";
    private static final String URL_PREFIX = "http";
    private static final String MIRROR = "mirror";
    private static final double MIN_SCALE = 0.1;
    private static final double MAX_SCALE = 5.0;
    private static final int MAX_GIVE = 64;
    private static final List<String> BOOLEANS = List.of("true", "false");
    private static final List<String> LIST_OPERATIONS = List.of("add", "set", "remove", "clear");
    private static final List<String> LIST_OPERATIONS_WITHOUT_SET = List.of("add", "remove", "list", "clear");
    private static final List<String> PHRASE_OPERATIONS = List.of("add", "remove", "list", "clear", "mode");
    private static final BiFunction<CommandContext, Integer, List<String>> NO_OPTIONS = (context, index) -> List.of();

    public NpcCommand(GlacedNPCs plugin) {
        super(plugin, Permissions.COMMAND_NPC, Lang.HELP_NPC);
        register(Subcommand.builder("create").usage("<id> [skin]", 1).playerOnly().executes(this::create));
        register(Subcommand.builder("help").executes(context -> sendHelp(context.sender(), "npc")));
        register(Subcommand.builder("list").executes(this::list));
        register(Subcommand.builder("select").usage("[id]", 0).complete((context, index) -> index == 0 ? npcIds() : List.of())
                .executes(this::select));
        register(Subcommand.builder("deselect").executes(context -> {
            plugin.selection().clear(context.sender());
            plugin.messages().send(context.sender(), Lang.NPC_DESELECTED);
        }));
        register(npcCommand("remove", "<id>", 0, false, NO_OPTIONS,
                (context, npc) -> plugin.ownership().remove(npc, context.sender())));
        register(npcCommand("edit", "<id>", 0, true, NO_OPTIONS,
                (context, npc) -> new NpcEditorMenu(plugin, context.player(), npc).open()));
        register(npcCommand("tp", "<id>", 0, true, NO_OPTIONS, this::teleportTo));
        register(npcCommand("movehere", "<id>", 0, true, NO_OPTIONS, (context, npc) -> {
            npc.teleport(context.player().getLocation());
            done(context, npc);
        }));
        register(npcCommand("skin", "<id> <player|url|mirror>", 1, false,
                (context, index) -> index == 1 ? withMirror(onlinePlayers()) : List.of(), this::skin));
        register(npcCommand("name", "<id> <text|none>", 1, false, fixed(1, List.of(NONE)), (context, npc) -> {
            String name = context.joined(1);
            npc.setName(name.equalsIgnoreCase(NONE) ? "" : name);
            done(context, npc);
        }));
        register(npcCommand("line", "<id> <add|set|remove|clear> [line] [text]", 1, false,
                fixed(1, LIST_OPERATIONS), this::line));
        register(npcCommand("pose", "<id> <pose>", 1, false, fixed(1, names(NpcPose.class)),
                (context, npc) -> enumOption(context, NpcPose.class).ifPresent(pose -> {
                    npc.setPose(pose);
                    done(context, npc);
                })));
        register(npcCommand("glow", "<id> <color>", 1, false, fixed(1, names(NpcGlow.class)),
                (context, npc) -> enumOption(context, NpcGlow.class).ifPresent(glow -> {
                    npc.setGlow(glow);
                    done(context, npc);
                })));
        register(npcCommand("hand", "<id> <off|on_interact|automatic>", 1, false, fixed(1, names(HandMovement.class)),
                (context, npc) -> enumOption(context, HandMovement.class).ifPresent(movement -> {
                    npc.setHandMovement(movement);
                    done(context, npc);
                })));
        register(npcCommand("look", "<id> <true|false>", 1, false, fixed(1, BOOLEANS), (context, npc) -> {
            npc.setLookAtPlayers(Boolean.parseBoolean(context.arg(1)));
            done(context, npc);
        }));
        register(npcCommand("scale", "<id> <0.1-5>", 1, false, NO_OPTIONS,
                (context, npc) -> number(context, 1, MIN_SCALE, MAX_SCALE).ifPresent(scale -> {
                    npc.setScale(scale);
                    done(context, npc);
                })));
        register(npcCommand("chunkloader", "<id> <true|false>", 1, false, fixed(1, BOOLEANS), (context, npc) -> {
            npc.setChunkLoader(Boolean.parseBoolean(context.arg(1)));
            done(context, npc);
        }));
        register(npcCommand("permission", "<id> <node|none>", 1, false, fixed(1, List.of(NONE)), (context, npc) -> {
            npc.setPermission(context.arg(1).equalsIgnoreCase(NONE) ? "" : context.arg(1));
            done(context, npc);
        }));
        register(npcCommand("phrase", "<id> <add|remove|list|clear|mode> [value]", 1, false,
                this::completePhrase, this::phrase));
        register(npcCommand("action", "<id> <add|remove|list|clear> [click] [type] [value]", 1, false,
                this::completeAction, this::action));
        register(Subcommand.builder("give").usage("<player> [amount]", 1)
                .complete((context, index) -> index == 0 ? onlinePlayers() : List.of())
                .executes(this::give));
        register(Subcommand.builder("reload").executes(context -> {
            plugin.reload();
            plugin.messages().send(context.sender(), Lang.RELOADED);
        }));
    }

    /**
     * A subcommand whose first argument is an NPC id; {@code options} completes the arguments after it.
     */
    private Subcommand npcCommand(String name, String usage, int extraArgs, boolean playerOnly,
                                  BiFunction<CommandContext, Integer, List<String>> options,
                                  BiConsumer<CommandContext, Npc> action) {
        Subcommand.Builder builder = Subcommand.builder(name).usage(usage, extraArgs)
                .complete((context, index) -> index == 0 ? npcIds() : options.apply(context, index));
        if (playerOnly) builder.playerOnly();
        return builder.executes(context -> withNpcId(context, name, usage, extraArgs).ifPresent(
                resolved -> find(resolved).ifPresent(npc -> action.accept(resolved, npc))));
    }

    /**
     * Puts the id of the selected NPC in front of the arguments when the sender left the id out.
     */
    private Optional<CommandContext> withNpcId(CommandContext context, String name, String usage, int extraArgs) {
        boolean idGiven = context.size() > extraArgs && (plugin.npcs().get(context.arg(0)).isPresent()
                || plugin.selection().get(context.sender()).isEmpty());
        if (idGiven) return Optional.of(context);
        Optional<String> selected = plugin.selection().get(context.sender());
        boolean fits = context.size() == extraArgs || (extraArgs > 0 && context.size() > extraArgs);
        if (selected.isPresent() && fits) {
            String[] args = new String[context.size() + 1];
            args[0] = selected.get();
            System.arraycopy(context.args(), 0, args, 1, context.size());
            return Optional.of(new CommandContext(context.sender(), args));
        }
        plugin.messages().send(context.sender(), selected.isPresent() ? Lang.USAGE : Lang.NPC_NONE_SELECTED,
                Placeholder.of("usage", "/npc " + name + " " + usage));
        return Optional.empty();
    }

    private void select(CommandContext context) {
        if (context.size() == 0) {
            plugin.selection().get(context.sender()).flatMap(plugin.npcs()::get).ifPresentOrElse(
                    npc -> plugin.messages().send(context.sender(), Lang.NPC_SELECTED, Placeholder.of("npc", npc.id())),
                    () -> plugin.messages().send(context.sender(), Lang.NPC_NONE_SELECTED));
            return;
        }
        find(context).ifPresent(npc -> {
            plugin.selection().select(context.sender(), npc);
            plugin.messages().send(context.sender(), Lang.NPC_SELECTED, Placeholder.of("npc", npc.id()));
        });
    }

    @Override
    protected void openMenu(Player player) {
        new NpcListMenu(plugin, player).open();
    }

    private void create(CommandContext context) {
        String id = context.arg(0).toLowerCase(Locale.ROOT);
        if (!Ids.isValid(id)) {
            plugin.messages().send(context.sender(), Lang.INVALID_ID);
            return;
        }
        if (plugin.npcs().get(id).isPresent()) {
            plugin.messages().send(context.sender(), Lang.NPC_EXISTS, Placeholder.of("npc", id));
            return;
        }
        Npc npc = plugin.npcs().create(id, context.player().getLocation());
        plugin.selection().select(context.sender(), npc);
        plugin.messages().send(context.sender(), Lang.NPC_CREATED, Placeholder.of("npc", id));
        if (context.size() > 1) applySkin(context, npc, context.arg(1));
    }

    private void list(CommandContext context) {
        if (plugin.npcs().all().isEmpty()) {
            plugin.messages().send(context.sender(), Lang.NPC_LIST_EMPTY);
            return;
        }
        plugin.messages().send(context.sender(), Lang.NPC_LIST_HEADER, Placeholder.of("count", plugin.npcs().all().size()));
        for (Npc npc : plugin.npcs().all()) {
            String owner = npc.owner().map(uuid -> Bukkit.getOfflinePlayer(uuid).getName()).orElse("-");
            context.sender().sendMessage(plugin.messages().format(Lang.NPC_LIST_ENTRY,
                    Placeholder.of("npc", npc.id()),
                    Placeholder.of("world", npc.position().world()),
                    Placeholder.of("owner", owner == null ? "?" : owner)));
        }
    }

    private void teleportTo(CommandContext context, Npc npc) {
        Location location = npc.position().toLocation();
        if (location == null) {
            plugin.messages().send(context.sender(), Lang.WORLD_NOT_LOADED, Placeholder.of("world", npc.position().world()));
            return;
        }
        context.player().teleport(location);
    }

    private void skin(CommandContext context, Npc npc) {
        String value = context.arg(1);
        if (value.equalsIgnoreCase(MIRROR)) {
            npc.setMirrorSkin(!npc.mirrorSkin());
            done(context, npc);
            return;
        }
        applySkin(context, npc, value);
    }

    private void applySkin(CommandContext context, Npc npc, String value) {
        plugin.messages().send(context.sender(), Lang.SKIN_LOADING, Placeholder.of("skin", value));
        boolean url = value.startsWith(URL_PREFIX);
        (url ? plugin.skins().byUrl(value) : plugin.skins().byName(value)).thenAccept(skin -> {
            if (skin.isEmpty()) {
                plugin.messages().send(context.sender(), url && !plugin.skins().canUseUrls()
                        ? Lang.SKIN_URL_DISABLED : Lang.SKIN_NOT_FOUND, Placeholder.of("skin", value));
                return;
            }
            npc.setMirrorSkin(false);
            npc.setSkin(skin.get());
            plugin.messages().send(context.sender(), Lang.SKIN_SET, Placeholder.of("skin", value));
        });
    }

    private void line(CommandContext context, Npc npc) {
        List<String> lines = new ArrayList<>(npc.lines());
        switch (context.arg(1).toLowerCase(Locale.ROOT)) {
            case "add" -> {
                if (!requireArgs(context, 3)) return;
                lines.add(context.joined(2));
            }
            case "set" -> {
                if (!requireArgs(context, 4)) return;
                OptionalInt index = lineIndex(context, 2, lines.size());
                if (index.isEmpty()) return;
                lines.set(index.getAsInt(), context.joined(3));
            }
            case "remove" -> {
                if (!requireArgs(context, 3)) return;
                OptionalInt index = lineIndex(context, 2, lines.size());
                if (index.isEmpty()) return;
                lines.remove(index.getAsInt());
            }
            case "clear" -> lines.clear();
            default -> {
                usage(context, "line <id> <add|set|remove|clear> [line] [text]");
                return;
            }
        }
        npc.setLines(lines);
        done(context, npc);
    }

    private void phrase(CommandContext context, Npc npc) {
        NpcPhrases phrases = npc.phrases();
        switch (context.arg(1).toLowerCase(Locale.ROOT)) {
            case "add" -> {
                if (!requireArgs(context, 3)) return;
                phrases.add(context.joined(2));
            }
            case "remove" -> {
                if (!requireArgs(context, 3)) return;
                OptionalInt index = lineIndex(context, 2, phrases.size());
                if (index.isEmpty()) return;
                phrases.remove(index.getAsInt());
            }
            case "clear" -> phrases.clear();
            case "mode" -> {
                if (!requireArgs(context, 3)) return;
                Optional<NpcPhrases.Mode> mode = parseEnum(NpcPhrases.Mode.class, context.arg(2));
                if (mode.isEmpty()) {
                    invalidOption(context, NpcPhrases.Mode.class);
                    return;
                }
                phrases.setMode(mode.get());
            }
            case "list" -> {
                listNumbered(context, phrases.list());
                return;
            }
            default -> {
                usage(context, "phrase <id> <add|remove|list|clear|mode> [value]");
                return;
            }
        }
        npc.markChanged();
        done(context, npc);
    }

    private void action(CommandContext context, Npc npc) {
        switch (context.arg(1).toLowerCase(Locale.ROOT)) {
            case "add" -> {
                Optional<NpcAction> action = NpcActions.parse(context.joined(2));
                if (action.isEmpty()) {
                    plugin.messages().send(context.sender(), Lang.ACTION_INVALID);
                    return;
                }
                npc.addAction(action.get());
            }
            case "remove" -> {
                if (!requireArgs(context, 3)) return;
                OptionalInt index = lineIndex(context, 2, npc.actions().size());
                if (index.isEmpty()) return;
                npc.removeAction(index.getAsInt());
            }
            case "clear" -> npc.clearActions();
            case "list" -> {
                listNumbered(context, npc.actions().stream().map(action -> action.click().name().toLowerCase(Locale.ROOT)
                        + " " + action.type().name().toLowerCase(Locale.ROOT) + " " + action.value()).toList());
                return;
            }
            default -> {
                usage(context, "action <id> <add|remove|list|clear> [click] [type] [value]");
                return;
            }
        }
        done(context, npc);
    }

    private void give(CommandContext context) {
        Player target = Bukkit.getPlayerExact(context.arg(0));
        if (target == null) {
            plugin.messages().send(context.sender(), Lang.PLAYER_NOT_FOUND, Placeholder.of("player", context.arg(0)));
            return;
        }
        int amount = 1;
        if (context.size() > 1) {
            OptionalDouble parsed = number(context, 1, 1, MAX_GIVE);
            if (parsed.isEmpty()) return;
            amount = (int) parsed.getAsDouble();
        }
        target.getInventory().addItem(plugin.ownership().createGenerator(amount))
                .values().forEach(left -> target.getWorld().dropItemNaturally(target.getLocation(), left));
        plugin.messages().send(context.sender(), Lang.GENERATOR_GIVEN,
                Placeholder.of("player", target.getName()), Placeholder.of("amount", amount));
    }

    private Optional<Npc> find(CommandContext context) {
        Optional<Npc> npc = plugin.npcs().get(context.arg(0));
        if (npc.isEmpty()) plugin.messages().send(context.sender(), Lang.NPC_NOT_FOUND, Placeholder.of("npc", context.arg(0)));
        return npc;
    }

    private void done(CommandContext context, Npc npc) {
        plugin.messages().send(context.sender(), Lang.NPC_UPDATED, Placeholder.of("npc", npc.id()));
    }

    private boolean requireArgs(CommandContext context, int count) {
        if (context.size() >= count) return true;
        plugin.messages().send(context.sender(), Lang.MISSING_ARGUMENTS);
        return false;
    }

    private void usage(CommandContext context, String usage) {
        plugin.messages().send(context.sender(), Lang.USAGE, Placeholder.of("usage", "/npc " + usage));
    }

    private OptionalInt lineIndex(CommandContext context, int argument, int size) {
        try {
            int index = Integer.parseInt(context.arg(argument)) - 1;
            if (index >= 0 && index < size) return OptionalInt.of(index);
        } catch (NumberFormatException ignored) {
            // falls through to the error below
        }
        plugin.messages().send(context.sender(), Lang.INVALID_LINE, Placeholder.of("max", size));
        return OptionalInt.empty();
    }

    private OptionalDouble number(CommandContext context, int argument, double min, double max) {
        try {
            double value = Double.parseDouble(context.arg(argument));
            if (value >= min && value <= max) return OptionalDouble.of(value);
        } catch (NumberFormatException ignored) {
            // falls through to the error below
        }
        plugin.messages().send(context.sender(), Lang.INVALID_NUMBER, Placeholder.of("min", min), Placeholder.of("max", max));
        return OptionalDouble.empty();
    }

    private <E extends Enum<E>> Optional<E> enumOption(CommandContext context, Class<E> type) {
        Optional<E> value = parseEnum(type, context.arg(1));
        if (value.isEmpty()) invalidOption(context, type);
        return value;
    }

    private <E extends Enum<E>> void invalidOption(CommandContext context, Class<E> type) {
        plugin.messages().send(context.sender(), Lang.INVALID_OPTION, Placeholder.of("options", String.join(", ", names(type))));
    }

    private void listNumbered(CommandContext context, List<String> values) {
        if (values.isEmpty()) {
            plugin.messages().send(context.sender(), Lang.LIST_EMPTY);
            return;
        }
        for (int index = 0; index < values.size(); index++) {
            context.sender().sendMessage(plugin.messages().format(Lang.LIST_ENTRY,
                    Placeholder.of("number", index + 1), Placeholder.of("value", values.get(index))));
        }
    }

    private List<String> completePhrase(CommandContext context, int index) {
        if (index == 1) return PHRASE_OPERATIONS;
        if (index == 2 && context.arg(1).equalsIgnoreCase("mode")) return names(NpcPhrases.Mode.class);
        return List.of();
    }

    private List<String> completeAction(CommandContext context, int index) {
        if (index == 1) return LIST_OPERATIONS_WITHOUT_SET;
        if (!context.arg(1).equalsIgnoreCase("add")) return List.of();
        if (index == 2) return names(ClickType.class);
        if (index == 3) return names(ActionType.class);
        return List.of();
    }

    private List<String> npcIds() {
        return plugin.npcs().all().stream().map(Npc::id).toList();
    }

    private static BiFunction<CommandContext, Integer, List<String>> fixed(int argument, List<String> options) {
        return (context, index) -> index == argument ? options : List.of();
    }

    private static List<String> withMirror(List<String> players) {
        List<String> options = new ArrayList<>(players);
        options.add(MIRROR);
        return options;
    }

    private static List<String> onlinePlayers() {
        return Bukkit.getOnlinePlayers().stream().map(Player::getName).toList();
    }

    private static <E extends Enum<E>> Optional<E> parseEnum(Class<E> type, String input) {
        try {
            return Optional.of(Enum.valueOf(type, input.toUpperCase(Locale.ROOT).replace('-', '_')));
        } catch (IllegalArgumentException exception) {
            return Optional.empty();
        }
    }

    private static <E extends Enum<E>> List<String> names(Class<E> type) {
        return Arrays.stream(type.getEnumConstants()).map(value -> value.name().toLowerCase(Locale.ROOT)).toList();
    }
}
