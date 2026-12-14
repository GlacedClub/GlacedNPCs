package club.glaced.npcs.util.text;

/**
 * A {@code {key}} in a message and the value that replaces it.
 */
public record Placeholder(String key, String value) {

    public static Placeholder of(String key, Object value) {
        return new Placeholder(key, String.valueOf(value));
    }

    public static String apply(String text, Placeholder... placeholders) {
        String result = text;
        for (Placeholder placeholder : placeholders) {
            result = result.replace('{' + placeholder.key() + '}', placeholder.value());
        }
        return result;
    }
}
