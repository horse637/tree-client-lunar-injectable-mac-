package me.horse.util;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

public final class Render3D implements MC {
    private Render3D() {
    }

    public static Vec3 camera(float partial) {
        Entity v = mc.getRenderViewEntity();
        return new Vec3(
                v.lastTickPosX + (v.posX - v.lastTickPosX) * partial,
                v.lastTickPosY + (v.posY - v.lastTickPosY) * partial,
                v.lastTickPosZ + (v.posZ - v.lastTickPosZ) * partial);
    }

    public static Vec3 interpolated(Entity e, float partial) {
        return new Vec3(
                e.lastTickPosX + (e.posX - e.lastTickPosX) * partial,
                e.lastTickPosY + (e.posY - e.lastTickPosY) * partial,
                e.lastTickPosZ + (e.posZ - e.lastTickPosZ) * partial);
    }

    public static void begin(boolean throughWalls) {
        GlStateManager.pushMatrix();
        GlStateManager.disableTexture2D();
        GlStateManager.disableLighting();
        GlStateManager.disableCull();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.depthMask(false);
        if (throughWalls) GlStateManager.disableDepth();
        GL11.glEnable(GL11.GL_LINE_SMOOTH);
        GlStateManager.shadeModel(GL11.GL_SMOOTH);
    }

    public static void end() {
        GlStateManager.shadeModel(GL11.GL_FLAT);
        GL11.glDisable(GL11.GL_LINE_SMOOTH);
        GlStateManager.enableDepth();
        GlStateManager.depthMask(true);
        GlStateManager.enableCull();
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
        GlStateManager.color(1, 1, 1, 1);
        GL11.glLineWidth(1);
        GlStateManager.popMatrix();
    }

    public static void color(int argb) {
        GlStateManager.color((argb >> 16 & 255) / 255f, (argb >> 8 & 255) / 255f, (argb & 255) / 255f, (argb >>> 24) / 255f);
    }

    // box in world coords
    public static void box(AxisAlignedBB box, int color, float lineWidth, boolean filled, float partial) {
        box(box, color, lineWidth, filled, partial, false);
    }

    // lineWidth 0 skips the outline
    public static void box(AxisAlignedBB box, int color, float lineWidth, boolean filled, float partial, boolean throughWalls) {
        Vec3 cam = camera(partial);
        AxisAlignedBB b = box.offset(-cam.xCoord, -cam.yCoord, -cam.zCoord);
        begin(throughWalls);
        if (filled) {
            color((color & 0xFFFFFF) | 0x30000000);
            filledBox(b);
        }
        if (lineWidth > 0) {
            color(color);
            GL11.glLineWidth(lineWidth);
            RenderGlobal.drawSelectionBoundingBox(b);
        }
        end();
    }

    public static void line(Vec3 from, Vec3 to, int color, float width, float partial) {
        Vec3 cam = camera(partial);
        begin(true);
        color(color);
        GL11.glLineWidth(width);
        WorldRenderer wr = Tessellator.getInstance().getWorldRenderer();
        wr.begin(GL11.GL_LINES, DefaultVertexFormats.POSITION);
        wr.pos(from.xCoord - cam.xCoord, from.yCoord - cam.yCoord, from.zCoord - cam.zCoord).endVertex();
        wr.pos(to.xCoord - cam.xCoord, to.yCoord - cam.yCoord, to.zCoord - cam.zCoord).endVertex();
        Tessellator.getInstance().draw();
        end();
    }

    // player sized box at a spot, used to show where the server thinks we are
    public static void playerBox(Vec3 feet, int color, float partial) {
        box(new AxisAlignedBB(feet.xCoord - 0.3, feet.yCoord, feet.zCoord - 0.3, feet.xCoord + 0.3, feet.yCoord + 1.8, feet.zCoord + 0.3),
                color, 1.5f, true, partial);
    }

    private static void filledBox(AxisAlignedBB b) {
        WorldRenderer wr = Tessellator.getInstance().getWorldRenderer();
        wr.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION);
        double[][] faces = {
                {b.minX, b.minY, b.minZ, b.maxX, b.minY, b.minZ, b.maxX, b.minY, b.maxZ, b.minX, b.minY, b.maxZ},
                {b.minX, b.maxY, b.minZ, b.minX, b.maxY, b.maxZ, b.maxX, b.maxY, b.maxZ, b.maxX, b.maxY, b.minZ},
                {b.minX, b.minY, b.minZ, b.minX, b.maxY, b.minZ, b.maxX, b.maxY, b.minZ, b.maxX, b.minY, b.minZ},
                {b.minX, b.minY, b.maxZ, b.maxX, b.minY, b.maxZ, b.maxX, b.maxY, b.maxZ, b.minX, b.maxY, b.maxZ},
                {b.minX, b.minY, b.minZ, b.minX, b.minY, b.maxZ, b.minX, b.maxY, b.maxZ, b.minX, b.maxY, b.minZ},
                {b.maxX, b.minY, b.minZ, b.maxX, b.maxY, b.minZ, b.maxX, b.maxY, b.maxZ, b.maxX, b.minY, b.maxZ}
        };
        for (double[] f : faces) {
            for (int i = 0; i < 12; i += 3) wr.pos(f[i], f[i + 1], f[i + 2]).endVertex();
        }
        Tessellator.getInstance().draw();
    }
}
