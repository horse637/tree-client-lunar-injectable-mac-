package me.horse.ui.render;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import org.lwjgl.opengl.GL11;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.font.FontRenderContext;
import java.awt.font.GlyphVector;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

// rasterizes a TTF at the exact pixel size on screen, so text stays sharp at any scale
public final class TextRenderer {
    private static final int PAD = 2;
    private static final int ATLAS_WIDTH = 1024;

    private final Font font;
    private final float size;
    private final String charset;
    private final Map<Integer, Atlas> atlases = new HashMap<>();

    TextRenderer(Font font, float size, String charset) {
        this.font = font;
        this.size = size;
        this.charset = charset;
    }

    private Atlas atlas() {
        int px = Math.max(4, Math.round(size * Ui.scale()));
        return atlases.computeIfAbsent(px, p -> new Atlas(font.deriveFont((float) p), charset));
    }

    public float width(String text) {
        Atlas atlas = atlas();
        float w = 0;
        for (int i = 0; i < text.length(); i++) {
            w += atlas.glyph(text.charAt(i)).advance;
        }
        return w / Ui.scale();
    }

    public float cap() {
        return atlas().cap / Ui.scale();
    }

    // y is the top of capital letters
    public float draw(String text, float x, float y, int color) {
        Atlas atlas = atlas();
        float s = Ui.scale();
        int baseline = Math.round(y * s) + atlas.cap;
        float pen = Math.round(x * s);

        begin(atlas, color);
        WorldRenderer wr = Tessellator.getInstance().getWorldRenderer();
        for (int i = 0; i < text.length(); i++) {
            Glyph g = atlas.glyph(text.charAt(i));
            if (g.w > 0) {
                quad(wr, atlas, g, Math.round(pen) + g.ox, baseline + g.oy);
            }
            pen += g.advance;
        }
        end();
        return (pen - Math.round(x * s)) / s;
    }

    public float drawMid(String text, float x, float midY, int color) {
        return draw(text, x, midY - cap() / 2, color);
    }

    public void drawRight(String text, float right, float midY, int color) {
        drawMid(text, right - width(text), midY, color);
    }

    public void drawCenter(String text, float cx, float midY, int color) {
        drawMid(text, cx - width(text) / 2, midY, color);
    }

    // centers a single glyph on its visual bounds, meant for icons
    public void icon(char c, float cx, float cy, int color) {
        Atlas atlas = atlas();
        Glyph g = atlas.glyph(c);
        if (g.w == 0) return;
        float s = Ui.scale();
        int left = Math.round(cx * s - g.cx);
        int base = Math.round(cy * s - g.cy);
        begin(atlas, color);
        quad(Tessellator.getInstance().getWorldRenderer(), atlas, g, left + g.ox, base + g.oy);
        end();
    }

    // letter-spaced, for small caps-style section labels
    public void drawTracked(String text, float x, float y, float spacing, int color) {
        float pen = x;
        for (int i = 0; i < text.length(); i++) {
            String c = String.valueOf(text.charAt(i));
            draw(c, pen, y, color);
            pen += width(c) + spacing;
        }
    }

    public String trim(String text, float max) {
        if (width(text) <= max) return text;
        float dots = width("\u2026");
        StringBuilder sb = new StringBuilder();
        float w = 0;
        Atlas atlas = atlas();
        for (int i = 0; i < text.length(); i++) {
            float next = atlas.glyph(text.charAt(i)).advance / Ui.scale();
            if (w + next + dots > max) break;
            sb.append(text.charAt(i));
            w += next;
        }
        return sb.toString().trim() + "\u2026";
    }

    private void begin(Atlas atlas, int color) {
        float a = (color >>> 24) / 255f * Render2D.alpha();
        GlStateManager.enableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GlStateManager.disableAlpha();
        GlStateManager.bindTexture(atlas.texture);
        GlStateManager.color((color >> 16 & 255) / 255f, (color >> 8 & 255) / 255f, (color & 255) / 255f, a);
        GlStateManager.pushMatrix();
        float inv = 1 / Ui.scale();
        GlStateManager.scale(inv, inv, 1);
        Tessellator.getInstance().getWorldRenderer().begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
    }

    private void end() {
        Tessellator.getInstance().draw();
        GlStateManager.popMatrix();
        GlStateManager.enableAlpha();
        GlStateManager.color(1, 1, 1, 1);
    }

    private static void quad(WorldRenderer wr, Atlas atlas, Glyph g, float x, float y) {
        float u0 = g.u / (float) atlas.width, v0 = g.v / (float) atlas.height;
        float u1 = (g.u + g.w) / (float) atlas.width, v1 = (g.v + g.h) / (float) atlas.height;
        wr.pos(x, y + g.h, 0).tex(u0, v1).endVertex();
        wr.pos(x + g.w, y + g.h, 0).tex(u1, v1).endVertex();
        wr.pos(x + g.w, y, 0).tex(u1, v0).endVertex();
        wr.pos(x, y, 0).tex(u0, v0).endVertex();
    }

    private static final class Glyph {
        int u, v, w, h, ox, oy;
        float advance, cx, cy;
    }

    private static final Glyph EMPTY = new Glyph();

    private static final class Atlas {
        final Glyph[] ascii = new Glyph[256];
        final Map<Character, Glyph> extra = new HashMap<>();
        final int texture;
        final int width;
        final int height;
        final int cap;

        Atlas(Font font, String chars) {
            FontRenderContext frc = new FontRenderContext(new AffineTransform(), true, false);
            GlyphVector[] vectors = new GlyphVector[chars.length()];
            Glyph[] glyphs = new Glyph[chars.length()];

            int x = 0, y = 0, row = 0;
            for (int i = 0; i < chars.length(); i++) {
                GlyphVector gv = font.createGlyphVector(frc, new char[]{chars.charAt(i)});
                Rectangle bounds = gv.getPixelBounds(frc, 0, 0);
                Glyph g = new Glyph();
                g.advance = gv.getGlyphMetrics(0).getAdvanceX();
                if (!bounds.isEmpty()) {
                    g.w = bounds.width + PAD * 2;
                    g.h = bounds.height + PAD * 2;
                    g.ox = bounds.x - PAD;
                    g.oy = bounds.y - PAD;
                    g.cx = bounds.x + bounds.width / 2f;
                    g.cy = bounds.y + bounds.height / 2f;
                    if (x + g.w > ATLAS_WIDTH) {
                        x = 0;
                        y += row;
                        row = 0;
                    }
                    g.u = x;
                    g.v = y;
                    x += g.w;
                    row = Math.max(row, g.h);
                }
                vectors[i] = gv;
                glyphs[i] = g;
            }

            width = ATLAS_WIDTH;
            height = Math.max(1, Integer.highestOneBit(Math.max(1, y + row) - 1) << 1);
            BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = image.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_OFF);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.setColor(Color.WHITE);
            for (int i = 0; i < glyphs.length; i++) {
                Glyph g = glyphs[i];
                if (g.w > 0) {
                    g2.drawGlyphVector(vectors[i], g.u - g.ox, g.v - g.oy);
                }
                char c = chars.charAt(i);
                if (c < 256) ascii[c] = g;
                else extra.put(c, g);
            }
            g2.dispose();

            texture = GL11.glGenTextures();
            TextureUtil.uploadTextureImageAllocate(texture, image, true, true);

            Rectangle h = font.createGlyphVector(frc, "H").getPixelBounds(frc, 0, 0);
            cap = h.isEmpty() ? Math.round(font.getSize2D() * 0.7f) : -h.y;
        }

        Glyph glyph(char c) {
            Glyph g = c < 256 ? ascii[c] : extra.get(c);
            if (g == null) g = ascii['?'];
            return g == null ? EMPTY : g;
        }
    }
}
