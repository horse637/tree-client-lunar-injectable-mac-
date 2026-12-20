package me.horse.ui.widget;

import me.horse.setting.StringSetting;
import me.horse.ui.Theme;
import me.horse.ui.render.Fonts;
import me.horse.ui.render.TextRenderer;

public final class TextWidget extends Widget {
    private final StringSetting setting;
    private final TextField field;

    public TextWidget(StringSetting setting) {
        this.setting = setting;
        this.field = new TextField("Type and press enter", (char) 0, 128).onSubmit(text -> {
            setting.set(text.trim());
        });
        field.setText(setting.get());
    }

    @Override
    public float height() {
        return 32;
    }

    @Override
    public void render(float mx, float my) {
        if (!field.isFocused() && !field.getText().equals(setting.get())) {
            field.setText(setting.get());
        }
        TextRenderer font = Fonts.regular(8.5f);
        font.drawMid(font.trim(setting.getName(), width), x, y + 5, Theme.SUB);
        field.render(x, y + 13, width, 18, mx, my);
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        boolean was = field.isFocused();
        boolean hit = field.mouseDown(mx, my, button);
        if (was && !hit) {
            setting.set(field.getText().trim());
        }
        return hit;
    }

    @Override
    public boolean keyTyped(char c, int key) {
        boolean used = field.keyTyped(c, key);
        if (used) setting.set(field.getText().trim());
        return used;
    }

    @Override
    public boolean isVisible() {
        return setting.isVisible();
    }
}
