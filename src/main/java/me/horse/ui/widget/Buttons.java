package me.horse.ui.widget;

import me.horse.ui.Theme;
import me.horse.ui.render.Fonts;
import me.horse.ui.render.Render2D;
import me.horse.ui.render.Ui;

public final class Buttons {
    private Buttons() {
    }

    public static boolean text(String label, float x, float y, float w, float h, boolean primary, float mx, float my) {
        boolean hover = Ui.inside(mx, my, x, y, w, h);
        if (primary) {
            Render2D.shadow(x, y + 2, w, h, 6, 6, Theme.accent(hover ? 0.35f : 0.2f));
            Render2D.rect(x, y, w, h, 6, Theme.accent());
            if (hover) Render2D.rect(x, y, w, h, 6, 0x1AFFFFFF);
            Fonts.semibold(9).drawCenter(label, x + w / 2, y + h / 2, Theme.onAccent());
        } else {
            Render2D.rect(x, y, w, h, 6, hover ? Theme.FIELD_HOVER : Theme.FIELD);
            Fonts.medium(9).drawCenter(label, x + w / 2, y + h / 2, hover ? Theme.TEXT : Theme.SUB);
        }
        return hover;
    }

    public static boolean icon(char icon, float cx, float cy, float size, boolean danger, float mx, float my) {
        float box = size + 10;
        boolean hover = Ui.inside(mx, my, cx - box / 2, cy - box / 2, box, box);
        if (hover) Render2D.rect(cx - box / 2, cy - box / 2, box, box, 6, danger ? 0x22F26D6D : Theme.FIELD_HOVER);
        Fonts.icons(size).icon(icon, cx, cy, hover ? danger ? Theme.DANGER : Theme.TEXT : Theme.MUTED);
        return hover;
    }

    public static boolean iconHit(float cx, float cy, float size, float mx, float my) {
        float box = size + 10;
        return Ui.inside(mx, my, cx - box / 2, cy - box / 2, box, box);
    }
}
