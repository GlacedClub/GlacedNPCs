package club.glaced.npcs.api;

import club.glaced.npcs.GlacedNPCs;

/**
 * Entry point for other plugins.
 *
 * <pre>{@code
 * GlacedNPCsApi api = GlacedNPCsApi.get();
 * Npc guide = api.npcs().create("guide", location);
 * guide.setPose(NpcPose.SITTING);
 * }</pre>
 */
public interface GlacedNPCsApi {

    /**
     * The running instance.
     *
     * @throws IllegalStateException when GlacedNPCs is not enabled
     */
    static GlacedNPCsApi get() {
        return GlacedNPCs.api();
    }

    NpcRegistry npcs();

    HologramRegistry holograms();
}
