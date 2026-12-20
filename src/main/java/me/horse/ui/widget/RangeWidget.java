package me.horse.ui.widget;

import me.horse.setting.RangeSetting;
import me.horse.ui.Theme;
import me.horse.ui.render.Animation;
import me.horse.ui.render.Fonts;
import me.horse.ui.render.Render2D;
import me.horse.ui.render.TextRenderer;
import me.horse.ui.render.Ui;

import static me.horse.ui.widget.SliderWidget.KNOB;

public final class RangeWidget extends Widget {
    private final RangeSetting setting;
    private final Animation low;
    private final Animation high;
    private final Animation lowFocus = new Animation(0, 16);
    private final Animation highFocus = new Animation(0, 16);
    private int dragging = -1;

    public RangeWidget(RangeSetting setting) {
        this.setting = setting;
        this.low = new Animation(norm(setting.getLow()), 22);
        this.high = new Animation(norm(setting.getHigh()), 22);
    }

    @Override
    public float height() {
        return 21;
    }

    @Override
    public void render(float mx, float my) {
        if (dragging == 0) setting.setLow(value(mx));
        if (dragging == 1) setting.setHigh(value(mx));
        low.set(norm(setting.getLow()));
        high.set(norm(setting.getHigh()));

        float left = x + KNOB, span = width - KNOB * 2;
        float lx = left + span * low.get();
        float hx = left + span * high.get();
        int near = hovered(mx, my) ? closest(mx, lx, hx) : -1;
        lowFocus.set(dragging == 0 || dragging < 0 && near == 0);
        highFocus.set(dragging == 1 || dragging < 0 && near == 1);

        String value = setting.format();
        TextRenderer label = Fonts.regular(8.5f);
        float vw = SliderWidget.valueText(value, x + width, y + 5, dragging >= 0);
        label.drawMid(label.trim(setting.getName(), width - vw - 8), x, y + 5, Theme.SUB);

        float ty = y + 15.5f;
        Render2D.rect(x, ty - 1.25f, width, 2.5f, 1.25f, Theme.TRACK);
        Render2D.rect(lx, ty - 1.25f, hx - lx, 2.5f, 1.25f, Theme.accent());
        SliderWidget.knob(lx, ty, lowFocus.get());
        SliderWidget.knob(hx, ty, highFocus.get());
    }

    private int closest(float mx, float lx, float hx) {
        if (Math.abs(hx - lx) < 0.5f) return mx > hx ? 1 : 0;
        return Math.abs(mx - lx) <= Math.abs(mx - hx) ? 0 : 1;
    }

    private double value(float mx) {
        float pct = Ui.clamp((mx - x - KNOB) / (width - KNOB * 2), 0, 1);
        return setting.getMin() + pct * (setting.getMax() - setting.getMin());
    }

    private float norm(double v) {
        return (float) ((v - setting.getMin()) / (setting.getMax() - setting.getMin()));
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (button != 0 || !hovered(mx, my)) return false;
        float left = x + KNOB, span = width - KNOB * 2;
        dragging = closest(mx, left + span * norm(setting.getLow()), left + span * norm(setting.getHigh()));
        if (dragging == 0) setting.setLow(value(mx));
        else setting.setHigh(value(mx));
        return true;
    }

    @Override
    public void mouseUp(float mx, float my, int button) {
        dragging = -1;
    }

    @Override
    public boolean isVisible() {
        return setting.isVisible();
    }
}
