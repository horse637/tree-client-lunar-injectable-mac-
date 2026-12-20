package me.horse.ui.widget;

import me.horse.setting.ColorSetting;
import me.horse.ui.Theme;
import me.horse.ui.render.Animation;
import me.horse.ui.render.Colors;
import me.horse.ui.render.Fonts;
import me.horse.ui.render.Render2D;
import me.horse.ui.render.Ui;

public final class ColorWidget extends Widget {
    private static final float SPACING = 13;
    private static final float DOT = 4;

    private final ColorSetting setting;
    private final Animation[] focus;

    public ColorWidget(ColorSetting setting) {
        this.setting = setting;
        this.focus = new Animation[setting.getPresets().length];
        for (int i = 0; i < focus.length; i++) focus[i] = new Animation(0, 16);
    }

    private boolean inline() {
        return Fonts.regular(9.5f).width(setting.getName()) + 12 + swatchesWidth() <= width;
    }

    private float swatchesWidth() {
        return setting.getPresets().length * SPACING;
    }

    private float rowY() {
        return inline() ? y + 8 : y + 23;
    }

    private float startX() {
        return inline() ? x + width - swatchesWidth() + SPACING / 2 : x + SPACING / 2 - 1;
    }

    @Override
    public float height() {
        return inline() ? 16 : 32;
    }

    @Override
    public void render(float mx, float my) {
        Fonts.regular(8.5f).drawMid(setting.getName(), x, y + 8, Theme.SUB);
        int[] presets = setting.getPresets();
        float cy = rowY(), sx = startX();
        for (int i = 0; i < presets.length; i++) {
            float cx = sx + i * SPACING;
            boolean selected = setting.getRgb() == presets[i];
            focus[i].set(selected ? 1 : Ui.inside(mx, my, cx - 7, cy - 7, 14, 14) ? 0.45f : 0);
            float f = focus[i].get();
            if (f > 0.01f) Render2D.ring(cx, cy, DOT + 2.5f, 1.25f, Colors.withAlpha(presets[i], f));
            Render2D.circle(cx, cy, DOT - (selected ? 0.5f : 0), presets[i]);
        }
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (button != 0) return false;
        int[] presets = setting.getPresets();
        float cy = rowY(), sx = startX();
        for (int i = 0; i < presets.length; i++) {
            float cx = sx + i * SPACING;
            if (Ui.inside(mx, my, cx - 7, cy - 7, 14, 14)) {
                setting.set(presets[i]);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean isVisible() {
        return setting.isVisible();
    }
}
