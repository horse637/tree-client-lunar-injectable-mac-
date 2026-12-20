package me.horse.ui.render;

import me.horse.Tree;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GLContext;

import java.nio.FloatBuffer;
import java.util.ArrayDeque;
import java.util.Deque;

public final class Render2D {
    private static final FloatBuffer MATRIX = BufferUtils.createFloatBuffer(16);
    private static final Deque<int[]> SCISSORS = new ArrayDeque<>();
    private static final Deque<Float> ALPHAS = new ArrayDeque<>();

    private static Shader shader;
    private static boolean shaderFailed;
    private static float alpha = 1;

    private Render2D() {
    }

    public static void rect(float x, float y, float w, float h, float r, int color) {
        draw(x, y, w, h, r, r, r, r, color, color, false, 0, 0);
    }

    public static void rect(float x, float y, float w, float h, float tl, float tr, float br, float bl, int color) {
        draw(x, y, w, h, tl, tr, br, bl, color, color, false, 0, 0);
    }

    public static void gradient(float x, float y, float w, float h, float r, int left, int right) {
        draw(x, y, w, h, r, r, r, r, left, right, false, 0, 0);
    }

    public static void gradientV(float x, float y, float w, float h, float r, int top, int bottom) {
        draw(x, y, w, h, r, r, r, r, top, bottom, true, 0, 0);
    }

    public static void outline(float x, float y, float w, float h, float r, float stroke, int color) {
        draw(x, y, w, h, r, r, r, r, color, color, false, stroke, 0);
    }

    public static void shadow(float x, float y, float w, float h, float r, float soft, int color) {
        draw(x, y, w, h, r, r, r, r, color, color, false, 0, soft);
    }

    public static void circle(float cx, float cy, float radius, int color) {
        rect(cx - radius, cy - radius, radius * 2, radius * 2, radius, color);
    }

    public static void ring(float cx, float cy, float radius, float stroke, int color) {
        outline(cx - radius, cy - radius, radius * 2, radius * 2, radius, stroke, color);
    }

    public static void line(float x, float y, float w, int color) {
        draw(x, y, w, Ui.px(1), 0, 0, 0, 0, color, color, false, 0, 0);
    }

    public static void pushAlpha(float mul) {
        ALPHAS.push(alpha);
        alpha *= mul;
    }

    public static void popAlpha() {
        alpha = ALPHAS.isEmpty() ? 1 : ALPHAS.pop();
    }

    public static float alpha() {
        return alpha;
    }

    // clip in virtual units; works through translate/scale on the matrix stack
    public static void pushScissor(float x, float y, float w, float h) {
        MATRIX.clear();
        GL11.glGetFloat(GL11.GL_MODELVIEW_MATRIX, MATRIX);
        float sx = MATRIX.get(0), sy = MATRIX.get(5), tx = MATRIX.get(12), ty = MATRIX.get(13);
        int f = Ui.factor();
        int displayHeight = Minecraft.getMinecraft().displayHeight;

        int left = Math.round((x * sx + tx) * f);
        int top = Math.round((y * sy + ty) * f);
        int right = Math.round(((x + w) * sx + tx) * f);
        int bottom = Math.round(((y + h) * sy + ty) * f);

        int[] box = {left, top, right, bottom};
        int[] parent = SCISSORS.peek();
        if (parent != null) {
            box[0] = Math.max(box[0], parent[0]);
            box[1] = Math.max(box[1], parent[1]);
            box[2] = Math.min(box[2], parent[2]);
            box[3] = Math.min(box[3], parent[3]);
        }
        SCISSORS.push(box);
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        apply(box, displayHeight);
    }

    public static void popScissor() {
        SCISSORS.pop();
        int[] parent = SCISSORS.peek();
        if (parent == null) {
            GL11.glDisable(GL11.GL_SCISSOR_TEST);
        } else {
            apply(parent, Minecraft.getMinecraft().displayHeight);
        }
    }

    private static void apply(int[] box, int displayHeight) {
        int w = Math.max(0, box[2] - box[0]);
        int h = Math.max(0, box[3] - box[1]);
        GL11.glScissor(box[0], displayHeight - box[1] - h, w, h);
    }

    private static void draw(float x, float y, float w, float h, float tl, float tr, float br, float bl,
                             int c1, int c2, boolean vertical, float stroke, float soft) {
        if (w <= 0 || h <= 0) return;
        int a = Colors.alpha(c1, alpha);
        int b = Colors.alpha(c2, alpha);
        if ((a >>> 24) == 0 && (b >>> 24) == 0) return;

        Shader s = shader();
        if (s == null && (stroke > 0 || soft > 0)) return;

        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GlStateManager.disableTexture2D();
        GlStateManager.disableAlpha();
        GlStateManager.shadeModel(GL11.GL_SMOOTH);

        float pad = s == null ? 0 : soft > 0 ? soft : 1;
        if (s != null) {
            float max = Math.min(w, h) / 2;
            s.bind();
            s.set("u_size", w, h);
            s.set("u_radius", Math.min(tl, max), Math.min(tr, max), Math.min(br, max), Math.min(bl, max));
            s.set("u_stroke", stroke);
            s.set("u_soft", soft);
        }

        float x0 = x - pad, y0 = y - pad, x1 = x + w + pad, y1 = y + h + pad;
        Tessellator tess = Tessellator.getInstance();
        WorldRenderer wr = tess.getWorldRenderer();
        wr.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX_COLOR);
        vertex(wr, x0, y1, -pad, h + pad, vertical ? b : a);
        vertex(wr, x1, y1, w + pad, h + pad, b);
        vertex(wr, x1, y0, w + pad, -pad, vertical ? a : b);
        vertex(wr, x0, y0, -pad, -pad, a);
        tess.draw();

        if (s != null) Shader.unbind();
        GlStateManager.shadeModel(GL11.GL_FLAT);
        GlStateManager.enableTexture2D();
        GlStateManager.enableAlpha();
    }

    private static void vertex(WorldRenderer wr, float x, float y, float u, float v, int c) {
        wr.pos(x, y, 0).tex(u, v).color(c >> 16 & 255, c >> 8 & 255, c & 255, c >>> 24).endVertex();
    }

    private static Shader shader() {
        if (shader == null && !shaderFailed) {
            try {
                if (!GLContext.getCapabilities().OpenGL20) throw new IllegalStateException("no GL 2.0");
                shader = new Shader("rect");
            } catch (Exception e) {
                shaderFailed = true;
                Tree.LOGGER.error("Rounded rect shader unavailable, falling back to plain quads", e);
            }
        }
        return shader;
    }
}
