package club.glaced.npcs.util;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Per-player cooldowns keyed by any string, such as an NPC id.
 */
public final class Cooldowns {

    private final Map<String, Long> expiries = new ConcurrentHashMap<>();
    private final long durationMillis;

    public Cooldowns(long durationMillis) {
        this.durationMillis = durationMillis;
    }

    /**
     * Starts the cooldown and returns {@code true}, or returns {@code false} while it is still running.
     */
    public boolean tryAcquire(UUID player, String key) {
        long now = System.currentTimeMillis();
        String id = player + ":" + key;
        Long expiry = expiries.get(id);
        if (expiry != null && expiry > now) return false;
        expiries.put(id, now + durationMillis);
        return true;
    }

    public void forget(UUID player) {
        String prefix = player + ":";
        expiries.keySet().removeIf(id -> id.startsWith(prefix));
    }
}
