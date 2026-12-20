package me.horse.ui.widget;

import me.horse.setting.ModeSetting;
import me.horse.ui.Theme;
import me.horse.ui.render.Animation;
import me.horse.ui.render.Colors;
import me.horse.ui.render.Fonts;
import me.horse.ui.render.Icons;
import me.horse.ui.render.Render2D;
import me.horse.ui.render.TextRenderer;
import me.horse.ui.render.Ui;
import net.minecraft.client.renderer.GlStateManager;

import java.util.List;

public final class ModeWidget extends Widget {
    private static final float ROW = 15;
    private static final float OPTION = 14;

    private final ModeSetting setting;
    private final Animation open = new Animation(0, 18);
    private final Animation hover = new Animation(0, 16);
    private boolean expanded;

    public ModeWidget(ModeSetting setting) {
        this.setting = setting;
    }

    private float listHeight() {
        return setting.getModes().size() * OPTION + 6;
    }

    @Override
    public float height() {
        return ROW + open.get() * (listHeight() + 4);
    }

    @Override
    public void render(float mx, float my) {
        open.set(expanded);
        float o = open.get();
        TextRenderer value = Fonts.medium(8);
        float boxW = 26;
        for (String mode : setting.getModes()) boxW = Math.max(boxW, value.width(mode) + 22);
        boxW = Math.min(boxW, width * 0.6f);
        float bx = x + width - boxW, by = y + 1, bh = 13;
        hover.set(Ui.inside(mx, my, bx, by, boxW, bh));

        TextRenderer label = Fonts.regular(8.5f);
        label.drawMid(label.trim(setting.getName(), width - boxW - 8), x, y + ROW / 2, Theme.SUB);

        Render2D.rect(bx, by, boxW, bh, 4, Colors.mix(Theme.FIELD, Theme.FIELD_HOVER, hover.get()));
        if (o > 0) Render2D.outline(bx, by, boxW, bh, 4, Ui.px(1), Theme.accent(0.5f * o));
        value.drawMid(value.trim(setting.get(), boxW - 24), bx + 6, by + bh / 2, Theme.TEXT);

        float cx = Ui.snap(bx + boxW - 8), cy = Ui.snap(by + bh / 2);
        GlStateManager.pushMatrix();
        GlStateManager.translate(cx, cy, 0);
        GlStateManager.rotate(180 * o, 0, 0, 1);
        Fonts.icons(7).icon(Icons.CHEVRON_DOWN, 0, 0, Theme.MUTED);
        GlStateManager.popMatrix();

        if (o <= 0.01f) return;
        float ly = y + ROW + 4, lh = listHeight();
        Render2D.pushScissor(x, ly, width, lh * o);
        Render2D.pushAlpha(o);
        Render2D.rect(x, ly, width, lh, 6, 0xFF1A1B20);
        Render2D.outline(x, ly, width, lh, 6, Ui.px(1), Theme.LINE);
        List<String> modes = setting.getModes();
        TextRenderer font = Fonts.regular(8.5f);
        for (int i = 0; i < modes.size(); i++) {
            String mode = modes.get(i);
            float oy = ly + 3 + i * OPTION;
            boolean selected = setting.is(mode);
            if (Ui.inside(mx, my, x, oy, width, OPTION) && my < ly + lh * o) {
                Render2D.rect(x + 3, oy, width - 6, OPTION, 4, Theme.HOVER);
            }
            font.drawMid(mode, x + 10, oy + OPTION / 2, selected ? Theme.accent() : Theme.SUB);
            if (selected) Fonts.icons(8).icon(Icons.CHECK, x + width - 12, oy + OPTION / 2, Theme.accent());
        }
        Render2D.popAlpha();
        Render2D.popScissor();
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (Ui.inside(mx, my, x, y, width, ROW)) {
            if (button == 0) expanded = !expanded;
            else if (button == 1) setting.cycle(true);
            return true;
        }
        if (expanded && open.get() > 0.9f) {
            float ly = y + ROW + 4;
            for (int i = 0; i < setting.getModes().size(); i++) {
                if (Ui.inside(mx, my, x, ly + 3 + i * OPTION, width, OPTION)) {
                    setting.set(setting.getModes().get(i));
                    expanded = false;
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public boolean isVisible() {
        return setting.isVisible();
    }
}
