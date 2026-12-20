package me.horse.ui.widget;

import me.horse.ui.Theme;
import me.horse.ui.render.Animation;
import me.horse.ui.render.Colors;
import me.horse.ui.render.Fonts;
import me.horse.ui.render.Render2D;
import me.horse.ui.render.TextRenderer;
import me.horse.ui.render.Ui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.ChatAllowedCharacters;
import org.lwjgl.input.Keyboard;

import java.util.function.Consumer;

public final class TextField {
    private final String placeholder;
    private final char icon;
    private final int maxLength;
    private final Animation focus = new Animation(0, 16);
    private Consumer<String> onSubmit = s -> {
    };
    private String text = "";
    private boolean focused;
    private float x, y, w, h;

    public TextField(String placeholder, char icon, int maxLength) {
        this.placeholder = placeholder;
        this.icon = icon;
        this.maxLength = maxLength;
    }

    public TextField onSubmit(Consumer<String> onSubmit) {
        this.onSubmit = onSubmit;
        return this;
    }

    public void render(float x, float y, float w, float h, float mx, float my) {
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
        focus.set(focused);
        float f = focus.get();
        boolean hover = Ui.inside(mx, my, x, y, w, h);

        Render2D.rect(x, y, w, h, 6, hover && !focused ? 0xFF1A1B20 : 0xFF16171B);
        Render2D.outline(x, y, w, h, 6, Ui.px(1), Colors.mix(Theme.LINE, Theme.accent(0.55f), f));

        float tx = x + 9;
        if (icon != 0) {
            Fonts.icons(9).icon(icon, x + 12, y + h / 2, Colors.mix(Theme.FAINT, Theme.SUB, f));
            tx = x + 22;
        }
        TextRenderer font = Fonts.regular(9.5f);
        float avail = x + w - 8 - tx;
        if (text.isEmpty()) {
            font.drawMid(font.trim(placeholder, avail), tx, y + h / 2, Theme.FAINT);
        }
        float tw = font.width(text);
        float shift = Math.min(0, avail - tw - 2);
        Render2D.pushScissor(tx, y, avail + 2, h);
        if (!text.isEmpty()) font.drawMid(text, tx + shift, y + h / 2, Theme.TEXT);
        if (focused && System.currentTimeMillis() / 530 % 2 == 0) {
            float cap = font.cap();
            Render2D.rect(tx + shift + tw + 1, y + h / 2 - cap / 2 - 1.5f, Ui.px(1.5f), cap + 3, 0, Theme.accent());
        }
        Render2D.popScissor();
    }

    public boolean mouseDown(float mx, float my, int button) {
        focused = Ui.inside(mx, my, x, y, w, h);
        return focused;
    }

    public boolean keyTyped(char c, int key) {
        if (!focused) return false;
        if (key == Keyboard.KEY_ESCAPE) {
            focused = false;
        } else if (key == Keyboard.KEY_BACK) {
            if (GuiScreen.isCtrlKeyDown()) text = text.replaceAll("\\S*\\s*$", "");
            else if (!text.isEmpty()) text = text.substring(0, text.length() - 1);
        } else if (key == Keyboard.KEY_RETURN || key == Keyboard.KEY_NUMPADENTER) {
            onSubmit.accept(text);
        } else if (GuiScreen.isKeyComboCtrlA(key)) {
            text = "";
        } else if (ChatAllowedCharacters.isAllowedCharacter(c) && text.length() < maxLength) {
            text += c;
        }
        return true;
    }

    public void focus() {
        focused = true;
    }

    public void unfocus() {
        focused = false;
    }

    public boolean isFocused() {
        return focused;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }
}
