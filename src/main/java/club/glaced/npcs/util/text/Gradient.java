package club.glaced.npcs.util.text;

import java.util.List;

final class Gradient {

    private Gradient() {
    }

    static int colorAt(List<Integer> stops, int position, int length) {
        if (length <= 1) return stops.getFirst();
        double progress = (double) position / (length - 1) * (stops.size() - 1);
        int segment = Math.min((int) progress, stops.size() - 2);
        return mix(stops.get(segment), stops.get(segment + 1), progress - segment);
    }

    private static int mix(int from, int to, double ratio) {
        int red = channel(from >> 16, to >> 16, ratio);
        int green = channel(from >> 8, to >> 8, ratio);
        int blue = channel(from, to, ratio);
        return (red << 16) | (green << 8) | blue;
    }

    private static int channel(int from, int to, double ratio) {
        int start = from & 0xFF;
        int end = to & 0xFF;
        return (int) Math.round(start + (end - start) * ratio);
    }
}
