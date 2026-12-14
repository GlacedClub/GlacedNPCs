package club.glaced.npcs.npc;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

/**
 * What an NPC says when it is clicked, picked at random or in order for each player.
 */
public final class NpcPhrases {

    private final List<String> phrases = new ArrayList<>();
    private final Map<UUID, Integer> cursors = new ConcurrentHashMap<>();
    private Mode mode = Mode.RANDOM;

    public List<String> list() {
        return List.copyOf(phrases);
    }

    public Mode mode() {
        return mode;
    }

    public void setMode(Mode mode) {
        this.mode = mode;
        cursors.clear();
    }

    public void add(String phrase) {
        phrases.add(phrase);
    }

    public void set(int index, String phrase) {
        phrases.set(index, phrase);
    }

    public void remove(int index) {
        phrases.remove(index);
        cursors.clear();
    }

    public void clear() {
        phrases.clear();
        cursors.clear();
    }

    public void replaceAll(List<String> values) {
        phrases.clear();
        phrases.addAll(values);
        cursors.clear();
    }

    public int size() {
        return phrases.size();
    }

    /**
     * The phrase this player hears now.
     */
    public Optional<String> next(UUID player) {
        if (phrases.isEmpty()) return Optional.empty();
        if (mode == Mode.RANDOM) return Optional.of(phrases.get(ThreadLocalRandom.current().nextInt(phrases.size())));
        int index = cursors.merge(player, 0, (current, ignored) -> (current + 1) % phrases.size()) % phrases.size();
        return Optional.of(phrases.get(index));
    }

    public void forget(UUID player) {
        cursors.remove(player);
    }

    public enum Mode {
        RANDOM,
        SEQUENTIAL;

        public Mode next() {
            return this == RANDOM ? SEQUENTIAL : RANDOM;
        }
    }
}
