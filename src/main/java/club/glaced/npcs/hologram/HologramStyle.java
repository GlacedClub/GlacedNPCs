package club.glaced.npcs.hologram;

/**
 * How a hologram looks. {@code background} is an ARGB color, 0 for none.
 */
public record HologramStyle(float scale, int background, boolean shadow, double spacing, double viewDistance) {

    public HologramStyle withScale(float value) {
        return new HologramStyle(value, background, shadow, spacing, viewDistance);
    }

    public HologramStyle withBackground(int value) {
        return new HologramStyle(scale, value, shadow, spacing, viewDistance);
    }

    public HologramStyle withShadow(boolean value) {
        return new HologramStyle(scale, background, value, spacing, viewDistance);
    }

    public HologramStyle withViewDistance(double value) {
        return new HologramStyle(scale, background, shadow, spacing, value);
    }

    double lineHeight(HologramLine line) {
        return line.height(spacing) * scale;
    }
}
