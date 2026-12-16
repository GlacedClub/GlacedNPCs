package club.glaced.npcs.config;

import club.glaced.npcs.util.item.ItemBuilder;
import club.glaced.npcs.util.text.Placeholder;
import club.glaced.npcs.util.text.Text;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Every text the players read, loaded from {@code lang/<language>.yml}. Missing keys fall back to English.
 */
public final class Messages {

    private static final List<String> BUNDLED = List.of("en", "it");

    private final YamlConfiguration language;
    private final YamlConfiguration fallback;

    private Messages(YamlConfiguration language, YamlConfiguration fallback) {
        this.language = language;
        this.fallback = fallback;
    }

    public static Messages load(JavaPlugin plugin, String code) {
        for (String bundled : BUNDLED) {
            if (!new File(plugin.getDataFolder(), "lang/" + bundled + ".yml").exists()) {
                plugin.saveResource("lang/" + bundled + ".yml", false);
            }
        }
        File file = new File(plugin.getDataFolder(), "lang/" + code + ".yml");
        if (!file.exists()) {
            plugin.getLogger().warning("Language '" + code + "' not found, using English.");
            file = new File(plugin.getDataFolder(), "lang/en.yml");
        }
        return new Messages(YamlConfiguration.loadConfiguration(file), bundled(plugin));
    }

    private static YamlConfiguration bundled(JavaPlugin plugin) {
        try (InputStream stream = plugin.getResource("lang/en.yml")) {
            if (stream == null) return new YamlConfiguration();
            return YamlConfiguration.loadConfiguration(new InputStreamReader(stream, StandardCharsets.UTF_8));
        } catch (IOException exception) {
            return new YamlConfiguration();
        }
    }

    /**
     * Sends a chat message with the plugin prefix.
     */
    public void send(CommandSender receiver, Lang message, Placeholder... placeholders) {
        String text = raw(message.path());
        if (text.isEmpty()) return;
        receiver.sendMessage(Text.legacy(raw(Lang.PREFIX.path()) + Placeholder.apply(text, placeholders)));
    }

    /**
     * Sends every line of a list message without the prefix.
     */
    public void sendLines(CommandSender receiver, Lang message, Placeholder... placeholders) {
        for (String line : lines(message.path(), placeholders)) receiver.sendMessage(line);
    }

    public String format(Lang message, Placeholder... placeholders) {
        return format(message.path(), placeholders);
    }

    public String format(String path, Placeholder... placeholders) {
        return Text.legacy(Placeholder.apply(raw(path), placeholders));
    }

    /**
     * The unformatted text of a key, for text that is formatted later (such as packets).
     */
    public String raw(String path) {
        return language.getString(path, fallback.getString(path, ""));
    }

    /**
     * The lines of a list key. A placeholder value holding line breaks becomes several lines.
     */
    public List<String> lines(String path, Placeholder... placeholders) {
        List<String> lines = new ArrayList<>();
        for (String line : rawLines(path)) {
            for (String part : Placeholder.apply(line, placeholders).split("\n", -1)) lines.add(Text.legacy(part));
        }
        return lines;
    }

    /**
     * A menu icon whose name and lore come from {@code <path>.name} and {@code <path>.lore}.
     */
    public ItemStack icon(Material material, String path, Placeholder... placeholders) {
        return icon(new ItemStack(material), path, placeholders);
    }

    public ItemStack icon(ItemStack base, String path, Placeholder... placeholders) {
        return ItemBuilder.of(base)
                .name(Placeholder.apply(raw(path + ".name"), placeholders))
                .lore(lines(path + ".lore", placeholders))
                .hideAttributes()
                .build();
    }

    private List<String> rawLines(String path) {
        return language.isList(path) ? language.getStringList(path) : fallback.getStringList(path);
    }
}
