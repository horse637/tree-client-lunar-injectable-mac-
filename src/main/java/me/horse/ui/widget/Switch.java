package me.horse.ui.widget;

import me.horse.ui.Theme;
import me.horse.ui.render.Colors;
import me.horse.ui.render.Render2D;

public final class Switch {
    public static final float WIDTH = 19;
    public static final float HEIGHT = 10.5f;

    private Switch() {
    }

    public static void draw(float x, float y, float on, float hover) {
        int track = Colors.mix(Colors.mix(Theme.TRACK, 0xFF34363E, hover), Theme.accent(), on);
        Render2D.rect(x, y, WIDTH, HEIGHT, HEIGHT / 2, track);
        float knob = HEIGHT - 3.5f;
        float kx = x + 1.75f + (WIDTH - 3.5f - knob) * on;
        Render2D.shadow(kx, y + 2.25f, knob, knob, knob / 2, 2, 0x55000000);
        Render2D.circle(kx + knob / 2, y + HEIGHT / 2, knob / 2, Colors.mix(0xFF9EA1AA, 0xFFFFFFFF, on));
    }
}
