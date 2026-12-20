package me.horse.ui.widget;

import me.horse.ui.Theme;
import me.horse.ui.render.Fonts;
import me.horse.ui.render.Render2D;
import me.horse.ui.render.TextRenderer;

import java.util.ArrayList;
import java.util.List;

// group title with a thin line running off to the right
public final class HeaderWidget extends Widget {
    private final String title;
    final List<Widget> members = new ArrayList<>();

    public HeaderWidget(String title) {
        this.title = title;
    }

    @Override
    public float height() {
        return 15;
    }

    @Override
    public void render(float mx, float my) {
        TextRenderer font = Fonts.semibold(8.5f);
        float mid = y + 9;
        float w = font.drawMid(title, x, mid, Theme.accent());
        Render2D.line(x + w + 6, mid, width - w - 6, Theme.LINE);
    }

    @Override
    public boolean isVisible() {
        return members.stream().anyMatch(Widget::isVisible);
    }
}
