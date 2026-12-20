package me.horse.ui.window;

import me.horse.module.Module;
import me.horse.ui.KeyBinder;
import me.horse.ui.Theme;
import me.horse.ui.render.Animation;
import me.horse.ui.render.Colors;
import me.horse.ui.render.Fonts;
import me.horse.ui.render.Icons;
import me.horse.ui.render.Render2D;
import me.horse.ui.render.TextRenderer;
import me.horse.ui.render.Ui;
import me.horse.ui.widget.BindWidget;
import me.horse.ui.widget.Switch;

import me.horse.setting.BooleanSetting;
import me.horse.setting.ModeSetting;
import me.horse.setting.NumberSetting;
import me.horse.setting.RangeSetting;
import me.horse.setting.Setting;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

// one compact line per module, settings open in the side column
final class ModuleRow {
    static final float HEIGHT = 27;

    private final Module module;
    private final Consumer<Module> open;
    private final BooleanSupplier selected;
    private final boolean hasSettings;
    private final Animation hover = new Animation(0, 16);
    private final Animation on;
    private final Animation sel = new Animation(0, 16);
    private final Animation switchHover = new Animation(0, 16);

    // description of whatever row the mouse has rested on, drawn by the screen on top of everything
    static String tooltip;
    static float tipX, tipY;

    private float x, y, w;
    private long hoverSince;
    private String summary = "";
    private long summaryAt;
    private float chevronX, eyeX, chipX, chipW, switchX;

    ModuleRow(Module module, Consumer<Module> open, BooleanSupplier selected) {
        this.module = module;
        this.open = open;
        this.selected = selected;
        this.hasSettings = !module.getSettings().isEmpty();
        this.on = new Animation(module.isEnabled() ? 1 : 0, 14);
    }

    void layout(float x, float y, float w) {
        this.x = x;
        this.y = y;
        this.w = w;
    }

    void render(float mx, float my) {
        float e = on.set(module.isEnabled()).get();
        float hv = hover.set(Ui.inside(mx, my, x, y, w, HEIGHT)).get();
        float s = sel.set(selected.getAsBoolean()).get();
        float mid = y + HEIGHT / 2;

        Render2D.rect(x, y, w, HEIGHT, 6, Colors.mix(Theme.CARD, Theme.CARD_HOVER, Math.max(hv, s)));
        if (e > 0.01f) Render2D.gradient(x, y, w, HEIGHT, 6, Theme.accent(0.13f * e), Theme.accent(0));
        if (e > 0.01f) Render2D.rect(x, y + 6, 2, HEIGHT - 12, 1, Theme.accent(e));
        if (s > 0.01f) Render2D.outline(x, y, w, HEIGHT, 6, Ui.px(1), Theme.accent(0.45f * s));

        float right = x + w - 9;
        if (hasSettings) {
            chevronX = right - 4;
            boolean hot = Ui.inside(mx, my, chevronX - 8, y, 16, HEIGHT);
            Fonts.icons(8).icon(Icons.CHEVRON_RIGHT, chevronX, mid, hot || s > 0.5f ? Theme.accent() : Theme.FAINT);
            right -= 16;
        }

        switchX = right - Switch.WIDTH;
        switchHover.set(Ui.inside(mx, my, switchX - 3, mid - 8, Switch.WIDTH + 6, 16));
        Switch.draw(switchX, mid - Switch.HEIGHT / 2, e, switchHover.get());
        right = switchX - 10;

        eyeX = right - 5;
        boolean eyeHot = Ui.inside(mx, my, eyeX - 7, mid - 7, 14, 14);
        if (eyeHot) Render2D.rect(eyeX - 8, mid - 8, 16, 16, 4, Theme.FIELD_HOVER);
        Fonts.icons(8.5f).icon(module.isHidden() ? Icons.EYE_OFF : Icons.EYE, eyeX, mid,
                eyeHot ? Theme.TEXT : module.isHidden() ? Theme.FAINT : Theme.MUTED);
        right = eyeX - 12;

        chipW = BindWidget.chip(module, right, mid - BindWidget.CHIP_H / 2, mx, my);
        chipX = right - chipW;
        right = chipX - 8;

        float max = right - (x + 11);
        TextRenderer name = Fonts.medium(9.5f);
        String n = name.trim(module.getName(), max);
        float nw = name.drawMid(n, x + 11, mid, Colors.mix(Theme.SUB, Theme.TEXT, Math.max(e, hv)));
        // quick read of the current settings, the description shows as a tooltip instead
        TextRenderer desc = Fonts.regular(7.5f);
        float room = max - nw - 8;
        String text = summary();
        if (text.isEmpty()) text = module.getDescription();
        if (room > 30) desc.drawMid(desc.trim(text, room), x + 19 + nw, mid + 0.5f, Theme.FAINT);

        boolean overText = Ui.inside(mx, my, x, y, right - x, HEIGHT);
        if (!overText) hoverSince = 0;
        else if (hoverSince == 0) hoverSince = System.currentTimeMillis();
        else if (System.currentTimeMillis() - hoverSince > 450) {
            tooltip = module.getDescription();
            tipX = mx;
            tipY = my;
        }
    }

    private String summary() {
        long now = System.currentTimeMillis();
        if (now - summaryAt < 250) return summary;
        summaryAt = now;
        StringBuilder b = new StringBuilder();
        for (Setting<?> st : module.getSettings()) {
            if (!st.isVisible()) continue;
            String part = null;
            if (st instanceof BooleanSetting) part = ((BooleanSetting) st).isEnabled() ? st.getName() : null;
            else if (st instanceof NumberSetting) part = ((NumberSetting) st).format() + " " + st.getName();
            else if (st instanceof RangeSetting) part = ((RangeSetting) st).format() + " " + st.getName();
            else if (st instanceof ModeSetting) part = ((ModeSetting) st).get();
            if (part == null) continue;
            if (b.length() > 0) b.append(", ");
            b.append(part);
            if (b.length() > 160) break;
        }
        return summary = b.toString();
    }

    boolean mouseDown(float mx, float my, int button) {
        if (!Ui.inside(mx, my, x, y, w, HEIGHT)) return false;
        float mid = y + HEIGHT / 2;
        if (button == 1 && hasSettings) {
            open.accept(module);
        } else if (button == 2 || button == 0 && Ui.inside(mx, my, chipX, mid - BindWidget.CHIP_H / 2, chipW, BindWidget.CHIP_H)) {
            KeyBinder.toggle(module);
        } else if (button == 0 && Ui.inside(mx, my, eyeX - 7, mid - 7, 14, 14)) {
            module.setHidden(!module.isHidden());
        } else if (button == 0 && hasSettings && Ui.inside(mx, my, chevronX - 8, y, 16, HEIGHT)) {
            open.accept(module);
        } else if (button == 0) {
            module.toggle();
        }
        return true;
    }
}
