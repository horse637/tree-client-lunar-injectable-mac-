package me.horse.ui.widget;

import java.util.function.BooleanSupplier;
import me.horse.setting.Bindable;
import me.horse.setting.KeySetting;
import me.horse.module.Module;
import me.horse.ui.KeyBinder;
import me.horse.ui.Theme;
import me.horse.ui.render.Fonts;
import me.horse.ui.render.Render2D;
import me.horse.ui.render.TextRenderer;
import me.horse.ui.render.Ui;
import org.lwjgl.input.Keyboard;

public final class BindWidget extends Widget {
    private final Bindable bindable;
    private final BooleanSupplier visible;
    private final String label;

    public static final float CHIP_H = 13;

    public BindWidget(Module module) {
        this(module, "Keybind");
    }

    public BindWidget(Module module, String label) {
        this(module, label, () -> true);
    }

    public BindWidget(KeySetting setting) {
        this(setting, setting.getName(), setting::isVisible);
    }

    private BindWidget(Bindable bindable, String label, BooleanSupplier visible) {
        this.bindable = bindable;
        this.label = label;
        this.visible = visible;
    }

    @Override
    public boolean isVisible() {
        return visible.getAsBoolean();
    }

    @Override
    public float height() {
        return 15;
    }

    @Override
    public void render(float mx, float my) {
        Fonts.regular(8.5f).drawMid(label, x, y + 7.5f, Theme.SUB);
        chip(bindable, x + width, y + 1, mx, my);
    }

    // shared with the window rows. returns the chip width
    public static float chip(Bindable module, float right, float y, float mx, float my) {
        boolean binding = KeyBinder.isBinding(module);
        boolean none = module.getKey() == Keyboard.KEY_NONE;
        String text = binding ? "Press a key" : none ? "None" : KeyBinder.name(module.getKey());
        TextRenderer font = Fonts.medium(7.5f);
        float w = font.width(text) + 10, h = CHIP_H, x = right - w;
        boolean hover = Ui.inside(mx, my, x, y, w, h);
        Render2D.rect(x, y, w, h, 4, binding ? Theme.accent(0.16f) : hover ? Theme.FIELD_HOVER : Theme.FIELD);
        if (binding) Render2D.outline(x, y, w, h, 4, Ui.px(1), Theme.accent(0.6f));
        int color = binding ? Theme.accent() : none ? Theme.FAINT : Theme.SUB;
        font.drawCenter(text, x + w / 2, y + h / 2, color);
        return w;
    }

    public static float chipWidth(Bindable module) {
        boolean none = module.getKey() == Keyboard.KEY_NONE;
        String text = KeyBinder.isBinding(module) ? "Press a key" : none ? "None" : KeyBinder.name(module.getKey());
        return Fonts.medium(7.5f).width(text) + 10;
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        float w = chipWidth(bindable);
        if (button == 0 && Ui.inside(mx, my, x + width - w, y + 1, w, CHIP_H)) {
            KeyBinder.toggle(bindable);
            return true;
        }
        return false;
    }
}
