package me.horse.ui.render;

public final class Colors {
    private Colors() {
    }

    public static int alpha(int color, float mul) {
        int a = clamp(Math.round((color >>> 24) * mul));
        return a << 24 | color & 0xFFFFFF;
    }

    public static int withAlpha(int color, float alpha) {
        return clamp(Math.round(alpha * 255)) << 24 | color & 0xFFFFFF;
    }

    public static int mix(int from, int to, float t) {
        if (t <= 0) return from;
        if (t >= 1) return to;
        int a = lerp(from >>> 24, to >>> 24, t);
        int r = lerp(from >> 16 & 255, to >> 16 & 255, t);
        int g = lerp(from >> 8 & 255, to >> 8 & 255, t);
        int b = lerp(from & 255, to & 255, t);
        return a << 24 | r << 16 | g << 8 | b;
    }

    public static float luminance(int color) {
        return (0.2126f * (color >> 16 & 255) + 0.7152f * (color >> 8 & 255) + 0.0722f * (color & 255)) / 255f;
    }

    private static int lerp(int a, int b, float t) {
        return Math.round(a + (b - a) * t);
    }

    private static int clamp(int v) {
        return v < 0 ? 0 : Math.min(v, 255);
    }
}
