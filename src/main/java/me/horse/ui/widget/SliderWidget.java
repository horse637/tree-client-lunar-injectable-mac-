package me.horse.ui.widget;

import me.horse.setting.NumberSetting;
import me.horse.ui.Theme;
import me.horse.ui.render.Animation;
import me.horse.ui.render.Colors;
import me.horse.ui.render.Fonts;
import me.horse.ui.render.Render2D;
import me.horse.ui.render.TextRenderer;
import me.horse.ui.render.Ui;

public final class SliderWidget extends Widget {
    static final float KNOB = 3.75f;

    private final NumberSetting setting;
    private final Animation progress;
    private final Animation focus = new Animation(0, 16);
    private boolean dragging;

    public SliderWidget(NumberSetting setting) {
        this.setting = setting;
        this.progress = new Animation(normalized(), 22);
    }

    @Override
    public float height() {
        return 21;
    }

    @Override
    public void render(float mx, float my) {
        if (dragging) {
            setting.set(setting.getMin() + pct(mx) * (setting.getMax() - setting.getMin()));
        }
        focus.set(dragging || hovered(mx, my));
        progress.set(normalized());

        String value = setting.format();
        TextRenderer label = Fonts.regular(8.5f);
        float vw = valueText(value, x + width, y + 5, dragging);
        label.drawMid(label.trim(setting.getName(), width - vw - 8), x, y + 5, Theme.SUB);

        float ty = y + 15.5f;
        float left = x + KNOB, span = width - KNOB * 2;
        float kx = left + span * progress.get();
        Render2D.rect(x, ty - 1.25f, width, 2.5f, 1.25f, Theme.TRACK);
        Render2D.rect(x, ty - 1.25f, kx - x, 2.5f, 1.25f, Theme.accent());
        knob(kx, ty, focus.get());
    }

    // value sits on the label line, returns its width
    static float valueText(String value, float right, float mid, boolean active) {
        TextRenderer font = Fonts.medium(8);
        float w = font.width(value);
        font.drawMid(value, right - w, mid, active ? Theme.accent() : Theme.TEXT);
        return w;
    }

    static float valuePill(String value, float right, float y, boolean active) {
        TextRenderer font = Fonts.medium(8.5f);
        float w = font.width(value) + 10;
        Render2D.rect(right - w, y, w, 13, 4, active ? Theme.accent(0.18f) : Theme.FIELD);
        font.drawCenter(value, right - w / 2, y + 6.5f, active ? Theme.accent() : Theme.TEXT);
        return w;
    }

    static void knob(float cx, float cy, float focus) {
        if (focus > 0.01f) {
            Render2D.circle(cx, cy, KNOB + 3 * focus, Colors.withAlpha(Theme.accent(), 0.22f * focus));
        }
        Render2D.shadow(cx - KNOB, cy - KNOB + 0.5f, KNOB * 2, KNOB * 2, KNOB, 2.5f, 0x66000000);
        Render2D.circle(cx, cy, KNOB, 0xFFFFFFFF);
    }

    private float pct(float mx) {
        return Ui.clamp((mx - x - KNOB) / (width - KNOB * 2), 0, 1);
    }

    private float normalized() {
        return (float) ((setting.getDouble() - setting.getMin()) / (setting.getMax() - setting.getMin()));
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (button == 0 && hovered(mx, my)) {
            dragging = true;
            setting.set(setting.getMin() + pct(mx) * (setting.getMax() - setting.getMin()));
            return true;
        }
        return false;
    }

    @Override
    public void mouseUp(float mx, float my, int button) {
        dragging = false;
    }

    @Override
    public boolean isVisible() {
        return setting.isVisible();
    }
}
