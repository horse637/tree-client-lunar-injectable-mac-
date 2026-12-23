package me.horse.port.mc;

import me.horse.port.Engine;
import me.horse.port.event.EntityOpacityEvent;
import me.horse.port.event.EventBus;
import me.horse.port.game.entity.tracker.ServerPositionEntry;
import me.horse.port.game.entity.tracker.ServerPositionTracker;
import me.horse.port.game.render.FrozenPlayerRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;

// draws players where the engine says they are on the server, and handles see-through bodies
public final class EntityRenderPatch {
    private EntityRenderPatch() {}

    private static Entity moved;
    private static final double[] pos = new double[6];
    private static final float[] rot = new float[8];
    private static boolean faded;

    public static void pre(Entity e) {
        if (moved != null || ServerPositionTracker.INSTANCE == null) return;
        ServerPositionEntry t = ServerPositionTracker.INSTANCE.findTrackedPosition(e);
        if (t == null) return;
        moved = e;
        pos[0] = e.lastTickPosX;
        pos[1] = e.lastTickPosY;
        pos[2] = e.lastTickPosZ;
        pos[3] = e.posX;
        pos[4] = e.posY;
        pos[5] = e.posZ;
        rot[0] = e.prevRotationYaw;
        rot[1] = e.rotationYaw;
        rot[2] = e.prevRotationPitch;
        rot[3] = e.rotationPitch;
        e.lastTickPosX = t.previousX;
        e.lastTickPosY = t.previousY;
        e.lastTickPosZ = t.previousZ;
        e.posX = t.x;
        e.posY = t.y;
        e.posZ = t.z;
        e.prevRotationYaw = t.previousYaw;
        e.rotationYaw = t.yaw;
        e.prevRotationPitch = t.previousPitch;
        e.rotationPitch = t.pitch;
        if (e instanceof EntityLivingBase living) {
            rot[4] = living.prevRenderYawOffset;
            rot[5] = living.renderYawOffset;
            rot[6] = living.prevRotationYawHead;
            rot[7] = living.rotationYawHead;
            living.prevRenderYawOffset = t.previousRenderYawOffset;
            living.renderYawOffset = t.renderYawOffset;
            living.prevRotationYawHead = t.previousHeadYaw;
            living.rotationYawHead = t.headYaw;
        }
    }

    public static void post(Entity e) {
        if (moved == null || moved != e) return;
        moved = null;
        e.lastTickPosX = pos[0];
        e.lastTickPosY = pos[1];
        e.lastTickPosZ = pos[2];
        e.posX = pos[3];
        e.posY = pos[4];
        e.posZ = pos[5];
        e.prevRotationYaw = rot[0];
        e.rotationYaw = rot[1];
        e.prevRotationPitch = rot[2];
        e.rotationPitch = rot[3];
        if (e instanceof EntityLivingBase living) {
            living.prevRenderYawOffset = rot[4];
            living.renderYawOffset = rot[5];
            living.prevRotationYawHead = rot[6];
            living.rotationYawHead = rot[7];
        }
    }

    public static void fade(EntityLivingBase e) {
        EntityOpacityEvent event = new EntityOpacityEvent(e, 1.0F);
        FrozenPlayerRenderer frozen = Engine.frozenPlayerRenderListener != null ? Engine.frozenPlayerRenderListener.find(e) : null;
        if (frozen != null) event.bodyAlpha = frozen.opacity;
        EventBus.post(event);
        if (event.bodyAlpha >= 1.0F || event.invisible) return;
        faded = true;
        GlStateManager.pushMatrix();
        GlStateManager.color(1.0F, 1.0F, 1.0F, event.bodyAlpha);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);
        GlStateManager.alphaFunc(516, 0.003921569F);
    }

    public static void fadeEnd() {
        if (!faded) return;
        faded = false;
        GlStateManager.disableBlend();
        GlStateManager.alphaFunc(516, 0.1F);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.popMatrix();
    }
}
