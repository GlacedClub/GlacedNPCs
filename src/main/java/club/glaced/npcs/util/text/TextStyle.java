package club.glaced.npcs.util.text;

enum TextStyle {

    OBFUSCATED('k'),
    BOLD('l'),
    STRIKETHROUGH('m'),
    UNDERLINED('n'),
    ITALIC('o');

    private final char code;

    TextStyle(char code) {
        this.code = code;
    }

    char code() {
        return code;
    }

    static TextStyle byCode(char code) {
        for (TextStyle style : values()) {
            if (style.code == code) return style;
        }
        return null;
    }
}
