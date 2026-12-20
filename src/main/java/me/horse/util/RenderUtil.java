package me.horse.util;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import org.lwjgl.opengl.GL11;

public final class RenderUtil {
    private RenderUtil() {
    }

    public static void rect(float x, float y, float width, float height, int color) {
        Gui.drawRect((int) x, (int) y, (int) (x + width), (int) (y + height), color);
    }

    public static boolean hovered(int mouseX, int mouseY, float x, float y, float width, float height) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }

    public static int rainbow(long offsetMs, float saturation, float brightness) {
        float hue = ((System.currentTimeMillis() + offsetMs) % 4000L) / 4000f;
        return java.awt.Color.HSBtoRGB(hue, saturation, brightness);
    }

    private static void begin2d(int color) {
        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.color((color >> 16 & 255) / 255f, (color >> 8 & 255) / 255f, (color & 255) / 255f, (color >>> 24) / 255f);
    }

    private static void end2d() {
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
        GlStateManager.color(1, 1, 1, 1);
    }

    // float version, gui coords
    public static void fill(float x1, float y1, float x2, float y2, int color) {
        begin2d(color);
        WorldRenderer wr = Tessellator.getInstance().getWorldRenderer();
        wr.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION);
        wr.pos(x1, y2, 0).endVertex();
        wr.pos(x2, y2, 0).endVertex();
        wr.pos(x2, y1, 0).endVertex();
        wr.pos(x1, y1, 0).endVertex();
        Tessellator.getInstance().draw();
        end2d();
    }

    public static void border(float x1, float y1, float x2, float y2, float t, int color) {
        fill(x1 - t, y1 - t, x2 + t, y1, color);
        fill(x1 - t, y2, x2 + t, y2 + t, color);
        fill(x1 - t, y1, x1, y2, color);
        fill(x2, y1, x2 + t, y2, color);
    }

    public static void polygon(int color, float... xy) {
        begin2d(color);
        WorldRenderer wr = Tessellator.getInstance().getWorldRenderer();
        wr.begin(GL11.GL_TRIANGLE_FAN, DefaultVertexFormats.POSITION);
        for (int i = 0; i < xy.length; i += 2) wr.pos(xy[i], xy[i + 1], 0).endVertex();
        Tessellator.getInstance().draw();
        end2d();
    }

    public static int rgb(float r, float g, float b, float a) {
        return (int) (a * 255) << 24 | (int) (r * 255) << 16 | (int) (g * 255) << 8 | (int) (b * 255);
    }
}
