package club.glaced.npcs.util;

import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Pattern;

/**
 * Rules for the ids of NPCs and holograms.
 */
public final class Ids {

    private static final Pattern VALID = Pattern.compile("[a-z0-9_-]{1,32}");
    private static final String ALPHABET = "abcdefghijklmnopqrstuvwxyz0123456789";
    private static final int RANDOM_LENGTH = 6;

    private Ids() {
    }

    public static boolean isValid(String id) {
        return id != null && VALID.matcher(id).matches();
    }

    /**
     * A short random id with the given prefix, for NPCs placed by players.
     */
    public static String random(String prefix) {
        StringBuilder id = new StringBuilder(prefix);
        ThreadLocalRandom random = ThreadLocalRandom.current();
        for (int index = 0; index < RANDOM_LENGTH; index++) id.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
        return id.toString();
    }
}
