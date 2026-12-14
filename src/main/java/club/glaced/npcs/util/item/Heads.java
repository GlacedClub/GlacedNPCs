package club.glaced.npcs.util.item;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.profile.PlayerProfile;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.UUID;

/**
 * Player heads that show a skin texture.
 */
public final class Heads {

    private Heads() {
    }

    /**
     * A head wearing the skin of a {@code textures} property value, or a plain head when it cannot be read.
     */
    public static ItemStack fromTexture(String texture) {
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        URL skin = skinUrl(texture);
        if (skin == null || !(head.getItemMeta() instanceof SkullMeta meta)) return head;

        PlayerProfile profile = Bukkit.createPlayerProfile(UUID.nameUUIDFromBytes(texture.getBytes(StandardCharsets.UTF_8)), "glaced");
        profile.getTextures().setSkin(skin);
        meta.setOwnerProfile(profile);
        head.setItemMeta(meta);
        return head;
    }

    private static URL skinUrl(String texture) {
        if (texture == null || texture.isEmpty()) return null;
        try {
            String json = new String(Base64.getDecoder().decode(texture), StandardCharsets.UTF_8);
            JsonObject root = JsonParser.parseString(json).getAsJsonObject();
            String url = root.getAsJsonObject("textures").getAsJsonObject("SKIN").get("url").getAsString();
            return URI.create(url).toURL();
        } catch (IllegalArgumentException | IllegalStateException | NullPointerException | MalformedURLException exception) {
            return null;
        }
    }
}
