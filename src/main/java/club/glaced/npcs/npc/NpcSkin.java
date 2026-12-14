package club.glaced.npcs.npc;

import com.github.retrooper.packetevents.protocol.player.TextureProperty;

import java.util.List;

/**
 * A signed skin texture. {@code source} is the player name or URL it was taken from.
 */
public record NpcSkin(String source, String texture, String signature) {

    private static final String PROPERTY = "textures";

    public List<TextureProperty> properties() {
        return List.of(new TextureProperty(PROPERTY, texture, signature));
    }
}
