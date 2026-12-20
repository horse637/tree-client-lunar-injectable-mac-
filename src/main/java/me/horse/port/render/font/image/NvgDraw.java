package me.horse.port.render.font.image;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import org.lwjgl.opengl.GL11;

public final class NvgDraw {
    private static int fill = 0xFFFFFFFF;

    private NvgDraw() {
    }

    public static void fillRect(float x1, float y1, float x2, float y2) {
        fillRect(fill, x1, y1, x2, y2);
    }

    public static void fillRect(int color, float x1, float y1, float x2, float y2) {
        fill = color;
        fillGradientRect(color, color, x1, y1, x2, y2);
    }

    public static void fillGradientRect(int top, int bottom, float x1, float y1, float x2, float y2) {
        quad(top, top, bottom, bottom, x1, y1, x2, y2);
    }

    public static void fillGradientRect(int from, int to, float x1, float y1, float x2, float y2, float sx, float sy, float ex, float ey) {
        if (Math.abs(ex - sx) >= Math.abs(ey - sy)) quad(from, to, to, from, x1, y1, x2, y2);
        else quad(from, from, to, to, x1, y1, x2, y2);
    }

    public static void strokeRect(boolean inner, int color, float x1, float y1, float x2, float y2, float width) {
        float o = inner ? 0.0F : width;
        fillRect(color, x1 - o, y1 - o, x2 + o, y1 - o + width);
        fillRect(color, x1 - o, y2 + o - width, x2 + o, y2 + o);
        fillRect(color, x1 - o, y1 - o + width, x1 - o + width, y2 + o - width);
        fillRect(color, x2 + o - width, y1 - o + width, x2 + o, y2 + o - width);
    }

    public static void fillCircle(int color, float x, float y, float radius) {
        begin();
        WorldRenderer wr = Tessellator.getInstance().getWorldRenderer();
        wr.begin(GL11.GL_TRIANGLE_FAN, DefaultVertexFormats.POSITION_COLOR);
        color(wr.pos(x, y, 0), color).endVertex();
        for (int i = 0; i <= 32; i++) {
            double a = Math.PI * 2 * i / 32;
            color(wr.pos(x + Math.cos(a) * radius, y + Math.sin(a) * radius, 0), color).endVertex();
        }
        Tessellator.getInstance().draw();
        end();
    }

    public static void pushScissor(float x, float y, float w, float h) {
    }

    public static void popScissor() {
    }

    private static void quad(int tl, int tr, int br, int bl, float x1, float y1, float x2, float y2) {
        begin();
        WorldRenderer wr = Tessellator.getInstance().getWorldRenderer();
        wr.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
        color(wr.pos(x1, y2, 0), bl).endVertex();
        color(wr.pos(x2, y2, 0), br).endVertex();
        color(wr.pos(x2, y1, 0), tr).endVertex();
        color(wr.pos(x1, y1, 0), tl).endVertex();
        Tessellator.getInstance().draw();
        end();
    }

    private static WorldRenderer color(WorldRenderer wr, int c) {
        return wr.color(c >> 16 & 255, c >> 8 & 255, c & 255, c >>> 24);
    }

    private static void begin() {
        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.shadeModel(GL11.GL_SMOOTH);
    }

    private static void end() {
        GlStateManager.shadeModel(GL11.GL_FLAT);
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
    }
}
