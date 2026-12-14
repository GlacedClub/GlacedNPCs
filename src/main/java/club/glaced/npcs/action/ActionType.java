package club.glaced.npcs.action;

import club.glaced.npcs.util.Sounds;
import club.glaced.npcs.util.text.Text;
import org.bukkit.Bukkit;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Locale;
import java.util.Optional;
import java.util.function.BiConsumer;

/**
 * What an action does with its value, once placeholders are resolved.
 */
public enum ActionType {

    PLAYER((context, value) -> context.player().performCommand(stripSlash(value))),
    CONSOLE((context, value) -> Bukkit.dispatchCommand(Bukkit.getConsoleSender(), stripSlash(value))),
    MESSAGE((context, value) -> context.player().sendMessage(Text.legacy(value))),
    SOUND((context, value) -> Sounds.play(context.player(), value, 1f, 1f)),
    SERVER(ActionType::connect);

    private static final String PROXY_CHANNEL = "BungeeCord";

    private final BiConsumer<ActionContext, String> executor;

    ActionType(BiConsumer<ActionContext, String> executor) {
        this.executor = executor;
    }

    void execute(ActionContext context, String value) {
        executor.accept(context, value);
    }

    public static Optional<ActionType> parse(String input) {
        try {
            return Optional.of(valueOf(input.toUpperCase(Locale.ROOT)));
        } catch (IllegalArgumentException exception) {
            return Optional.empty();
        }
    }

    public static String proxyChannel() {
        return PROXY_CHANNEL;
    }

    private static String stripSlash(String command) {
        return command.startsWith("/") ? command.substring(1) : command;
    }

    private static void connect(ActionContext context, String server) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (DataOutputStream out = new DataOutputStream(bytes)) {
            out.writeUTF("Connect");
            out.writeUTF(server);
        } catch (IOException exception) {
            throw new IllegalStateException("Cannot write the proxy message", exception);
        }
        context.player().sendPluginMessage(context.plugin(), PROXY_CHANNEL, bytes.toByteArray());
    }
}
