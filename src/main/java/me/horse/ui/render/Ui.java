package me.horse.ui.render;

// virtual units -> real pixels. set by the screen every frame
public final class Ui {
    private static float scale = 1;
    private static int factor = 1;

    private Ui() {
    }

    public static void set(float scale, int factor) {
        Ui.scale = scale;
        Ui.factor = factor;
    }

    public static float scale() {
        return scale;
    }

    static int factor() {
        return factor;
    }

    public static float px(float pixels) {
        return pixels / scale;
    }

    public static float snap(float v) {
        return Math.round(v * scale) / scale;
    }

    public static boolean inside(float mx, float my, float x, float y, float w, float h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    public static float clamp(float v, float min, float max) {
        return v < min ? min : v > max ? max : v;
    }
}
