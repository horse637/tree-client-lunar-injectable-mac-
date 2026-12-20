package me.horse.ui.dropdown;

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
import me.horse.ui.widget.SettingList;
import me.horse.ui.widget.ToggleWidget;
import org.lwjgl.input.Keyboard;

final class Entry {
    static final float ROW = 26;

    private final Module module;
    private final SettingList settings;
    private final Animation open = new Animation(0, 14);
    private final Animation hover = new Animation(0, 16);
    private final Animation on;
    private boolean expanded;
    private float x, y, w;

    Entry(Module module) {
        this.module = module;
        this.settings = SettingList.of(module)
                .add(new BindWidget(module))
                .add(new ToggleWidget("Show in array list", () -> !module.isHidden(), () -> module.setHidden(!module.isHidden())));
        this.on = new Animation(module.isEnabled() ? 1 : 0, 14);
    }

    float height() {
        float o = open.get();
        return ROW + (o > 0 ? o * (settings.height() + 18) : 0);
    }

    void render(float x, float y, float w, float mx, float my) {
        this.x = x;
        this.y = y;
        this.w = w;
        open.set(expanded);
        float o = open.get();
        float e = on.set(module.isEnabled()).get();
        float hv = hover.set(Ui.inside(mx, my, x, y, w, ROW)).get();
        float mid = y + ROW / 2;

        if (hv > 0.01f) Render2D.rect(x + 6, y + 1, w - 12, ROW - 2, 6, Colors.withAlpha(0xFFFFFF, 0.04f * hv));
        if (e > 0.01f) Render2D.rect(x + 6, y + 8, 2.5f, ROW - 16, 1.25f, Theme.accent(e));

        boolean dotsHot = Ui.inside(mx, my, x + w - 26, y, 20, ROW);
        Fonts.icons(9.5f).icon(Icons.MORE, x + w - 16, mid, dotsHot ? Theme.TEXT : o > 0.5f ? Theme.SUB : Theme.FAINT);

        float right = x + w - 28;
        if (module.getKey() != Keyboard.KEY_NONE || KeyBinder.isBinding(module)) {
            TextRenderer key = Fonts.regular(8);
            String text = KeyBinder.isBinding(module) ? "..." : KeyBinder.name(module.getKey());
            key.drawRight(text, right, mid, KeyBinder.isBinding(module) ? Theme.accent() : Theme.FAINT);
            right -= key.width(text) + 8;
        }

        TextRenderer name = Fonts.medium(9.5f);
        name.drawMid(name.trim(module.getName(), right - x - 16), x + 16, mid,
                Colors.mix(Theme.MUTED, Theme.TEXT, Math.max(e, hv * 0.7f)));

        if (o > 0.01f) {
            float h = height() - ROW;
            Render2D.pushScissor(x, y + ROW, w, h);
            Render2D.pushAlpha(o);
            Render2D.rect(x + 6, y + ROW, w - 12, h - 2, 7, 0x40000000);
            settings.render(x + 14, y + ROW + 8, w - 28, mx, my);
            Render2D.popAlpha();
            Render2D.popScissor();
        }
    }

    boolean mouseDown(float mx, float my, int button) {
        if (Ui.inside(mx, my, x, y, w, ROW)) {
            if (button == 1 || button == 0 && Ui.inside(mx, my, x + w - 26, y, 20, ROW)) expanded = !expanded;
            else if (button == 0) module.toggle();
            else if (button == 2) KeyBinder.toggle(module);
            return true;
        }
        return expanded && open.get() > 0.5f && settings.mouseDown(mx, my, button);
    }

    boolean keyTyped(char c, int key) {
        return expanded && settings.keyTyped(c, key);
    }

    void mouseUp(float mx, float my, int button) {
        settings.mouseUp(mx, my, button);
    }
}
