package me.horse.ui.hud;

import me.horse.Tree;
import me.horse.module.Module;
import me.horse.module.impl.render.HudModule;
import me.horse.ui.Theme;
import me.horse.ui.render.Animation;
import me.horse.ui.render.Colors;
import me.horse.ui.render.Fonts;
import me.horse.ui.render.Render2D;
import me.horse.ui.render.TextRenderer;
import me.horse.ui.render.Ui;
import me.horse.util.MC;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class HudRenderer implements MC {
    private static final float SIZE = 8.5f, ROW = 13, PAD = 5, MARGIN = 4;

    private final HudModule hud;
    private final Map<Module, Entry> entries = new HashMap<>();

    private static final class Entry {
        final Animation slide = new Animation(0, 14);
        final Animation y = new Animation(-1, 16);
    }

    public HudRenderer(HudModule hud) {
        this.hud = hud;
    }

    public void render(ScaledResolution sr) {
        float scale = Math.max(1, mc.displayHeight / 540f) * hud.scale.getFloat();
        Ui.set(scale, sr.getScaleFactor());
        float vw = mc.displayWidth / scale;

        GlStateManager.pushMatrix();
        float f = scale / sr.getScaleFactor();
        GlStateManager.scale(f, f, 1);
        if (hud.watermark.isEnabled()) watermark();
        if (hud.arrayList.isEnabled()) list(vw);
        GlStateManager.popMatrix();
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.enableTexture2D();
    }

    private void watermark() {
        TextRenderer bold = Fonts.semibold(SIZE + 0.5f), text = Fonts.medium(SIZE);
        String name = hud.lowercase.isEnabled() ? Tree.NAME.toLowerCase() : Tree.NAME;
        String info = Tree.VERSION + "  \u2022  " + Minecraft.getDebugFPS() + " fps";
        float h = ROW + 4, x = MARGIN, y = MARGIN;
        float w = PAD * 2 + 6 + bold.width(name) + 6 + text.width(info);

        Render2D.shadow(x, y, w, h, 5, 8, 0x50000000);
        Render2D.rect(x, y, w, h, 5, bg());
        Render2D.rect(x + 3, y + 4, 2, h - 8, 1, Theme.accent());
        float tx = x + PAD + 4;
        tx += bold.drawMid(name, tx, y + h / 2, Theme.accent());
        text.drawMid(info, tx + 6, y + h / 2, Theme.MUTED);
    }

    private void list(float vw) {
        TextRenderer font = Fonts.medium(SIZE);
        boolean lower = hud.lowercase.isEnabled();

        for (Module m : Tree.get().getModuleManager().getModules()) {
            boolean show = m.isEnabled() && !m.isHidden();
            Entry e = entries.get(m);
            if (e == null) {
                if (!show) continue;
                entries.put(m, e = new Entry());
            }
            e.slide.set(show);
        }

        List<Row> rows = new ArrayList<>();
        for (Map.Entry<Module, Entry> en : entries.entrySet()) {
            float s = en.getValue().slide.get();
            if (s <= 0.01f && en.getValue().slide.target() == 0) continue;
            Module m = en.getKey();
            String name = pretty(m.getName(), lower);
            String suffix = hud.suffixes.isEnabled() ? m.getSuffix() : null;
            if (suffix != null) suffix = suffix.replaceAll("\u00a7.", "").trim();
            if (suffix != null && suffix.isEmpty()) suffix = null;
            if (suffix != null && lower) suffix = suffix.toLowerCase();
            float w = font.width(name) + (suffix == null ? 0 : 5 + font.width(suffix));
            rows.add(new Row(m, en.getValue(), name, suffix, w, s));
        }
        rows.sort((a, b) -> Float.compare(b.w, a.w));

        boolean panel = hud.style.is("Panel"), minimal = hud.style.is("Minimal");
        boolean left = hud.bar.is("Left"), right = hud.bar.is("Right");
        float top = MARGIN, maxW = 0;
        for (Row r : rows) maxW = Math.max(maxW, r.w);

        if (panel && !rows.isEmpty() && hud.background.isEnabled()) {
            float total = 0;
            for (Row r : rows) total += ROW * r.s;
            float pw = maxW + PAD * 2 + 3;
            Render2D.shadow(vw - MARGIN - pw, top, pw, total + 4, 5, 8, 0x50000000);
            Render2D.rect(vw - MARGIN - pw, top, pw, total + 4, 5, bg());
            top += 2;
        }

        float y = top;
        for (int i = 0; i < rows.size(); i++) {
            Row r = rows.get(i);
            if (r.e.y.target() < 0 || r.e.y.get() < 0) r.e.y.snap(y);
            r.e.y.set(y);
            float ry = r.e.y.get();
            int color = color(i, rows.size());
            float slide = (1 - r.s) * (r.w + PAD * 2 + 8);

            Render2D.pushAlpha(r.s);
            if (panel) {
                float pw = maxW + PAD * 2 + 3, px = vw - MARGIN - pw;
                float tx = vw - MARGIN - PAD - r.w + slide;
                if (left || right) Render2D.rect(px + 2, ry + 2, 2, ROW - 4, 1, color);
                draw(Fonts.medium(SIZE), r, tx, ry + ROW / 2, color);
            } else {
                float w = r.w + PAD * 2;
                float x = vw - MARGIN - w + slide - (right ? 3 : 0);
                if (!minimal && hud.background.isEnabled()) {
                    boolean first = i == 0, last = i == rows.size() - 1;
                    float rad = 3;
                    Render2D.rect(x, ry, w, ROW, first ? rad : 0, first ? rad : 0, last ? rad : 0, last ? rad : 0, bg());
                }
                if (right) Render2D.rect(vw - MARGIN - 2 + slide, ry + 1.5f, 2, ROW - 3, 1, color);
                if (left) Render2D.rect(x - 3, ry + 1.5f, 2, ROW - 3, 1, color);
                draw(font, r, x + PAD, ry + ROW / 2, color);
            }
            Render2D.popAlpha();
            y += ROW * r.s;
        }

        entries.entrySet().removeIf(en -> en.getValue().slide.target() == 0 && en.getValue().slide.get() <= 0.01f);
    }

    private void draw(TextRenderer font, Row r, float x, float midY, int color) {
        float w = font.drawMid(r.name, x, midY, color);
        if (r.suffix != null) font.drawMid(r.suffix, x + w + 5, midY, Theme.MUTED);
    }

    private int bg() {
        return Colors.withAlpha(0xFF0E0F12, hud.opacity.getFloat());
    }

    private int color(int i, int count) {
        switch (hud.color.get()) {
            case "Accent":
                return Theme.accent();
            case "Rainbow": {
                float hue = ((System.currentTimeMillis() + i * 120L) % 4000) / 4000f;
                return 0xFF000000 | java.awt.Color.HSBtoRGB(hue, 0.5f, 1f);
            }
            case "White":
                return Theme.TEXT;
            default: {
                double t = (System.currentTimeMillis() / 1600.0 + i * 0.09) % 2;
                float k = (float) (t > 1 ? 2 - t : t);
                return Colors.mix(Theme.accent(), Colors.mix(Theme.accent(), 0xFFFFFFFF, 0.55f), k);
            }
        }
    }

    // "TeamsDetection" -> "teams detection", "PlayerESP" -> "player esp"
    private static String pretty(String name, boolean lower) {
        String s = name.replaceAll("(?<=[a-z0-9])(?=[A-Z])|(?<=[A-Z])(?=[A-Z][a-z])", " ");
        return lower ? s.toLowerCase() : s;
    }

    private static final class Row {
        final Module m;
        final Entry e;
        final String name, suffix;
        final float w, s;

        Row(Module m, Entry e, String name, String suffix, float w, float s) {
            this.m = m;
            this.e = e;
            this.name = name;
            this.suffix = suffix;
            this.w = w;
            this.s = s;
        }
    }
}
