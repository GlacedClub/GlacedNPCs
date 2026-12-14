package club.glaced.npcs.npc;

import club.glaced.npcs.util.Position;

/**
 * Lets an {@link Npc} tell its manager that it changed, without knowing the manager.
 */
interface NpcHooks {

    void changed(Npc npc);

    void moved(Npc npc, Position from);
}
