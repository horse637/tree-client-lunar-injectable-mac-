package me.horse.mixin.port;

import me.horse.port.event.BlockRaytraceEvent;
import me.horse.port.event.EventBus;
import me.horse.port.mc.EntityRendererPatch;
import me.horse.port.mc.PlayerPatch;
import me.horse.port.module.impl.combat.ReachModule;
import me.horse.port.rotation.handler.RenderRotationTracker;
import me.horse.port.util.Vec2f;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MouseHelper;
import net.minecraft.util.MovingObjectPosition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = EntityRenderer.class, priority = 1010)
public abstract class PortEntityRenderer {
    @Unique private boolean tree$swapped;
    @Unique private float tree$yaw, tree$pitch, tree$prevYaw, tree$prevPitch;

    @Redirect(method = "updateCameraAndRender", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/MouseHelper;mouseXYChange()V"))
    private void tree$mouse(MouseHelper helper, float partialTicks, long nanoTime) {
        Minecraft mc = Minecraft.getMinecraft();
        if (!PlayerPatch.on() || mc.thePlayer == null) {
            helper.mouseXYChange();
            return;
        }
        EntityRendererPatch.updateMouseInput((EntityRenderer) (Object) this, partialTicks);
        helper.deltaX = 0;
        helper.deltaY = 0;
        EntityRendererPatch.turned = true;
    }

    @Inject(method = "updateCameraAndRender", at = @At("RETURN"))
    private void tree$frameEnd(float partialTicks, long nanoTime, CallbackInfo ci) {
        EntityRendererPatch.turned = false;
    }

    @Inject(method = "renderWorld", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/EntityRenderer;getMouseOver(F)V", shift = At.Shift.AFTER))
    private void tree$cameraRotation(float partialTicks, long finishTimeNano, CallbackInfo ci) {
        EntityRendererPatch.turned = false;
        tree$swapped = false;
        Minecraft mc = Minecraft.getMinecraft();
        Vec2f tracked = RenderRotationTracker.INSTANCE.rotation;
        EntityPlayerSP p = mc.thePlayer;
        if (!PlayerPatch.on() || p == null || tree$cameraOverride(mc) || tracked == null || mc.getRenderViewEntity() != p) return;
        // render from where the user is looking, not where the engine turned the player
        tree$swapped = true;
        tree$yaw = p.rotationYaw;
        tree$pitch = p.rotationPitch;
        tree$prevYaw = p.prevRotationYaw;
        tree$prevPitch = p.prevRotationPitch;
        p.rotationYaw = p.prevRotationYaw = tracked.x;
        p.rotationPitch = p.prevRotationPitch = tracked.y;
    }

    @Unique
    private static boolean tree$cameraOverride(Minecraft mc) {
        return mc.tree$cameraOverride != null;
    }

    @Inject(method = "renderWorld", at = @At("RETURN"))
    private void tree$restoreRotation(float partialTicks, long finishTimeNano, CallbackInfo ci) {
        if (!tree$swapped) return;
        tree$swapped = false;
        EntityPlayerSP p = Minecraft.getMinecraft().thePlayer;
        if (p == null) return;
        p.rotationYaw = tree$yaw;
        p.rotationPitch = tree$pitch;
        p.prevRotationYaw = tree$prevYaw;
        p.prevRotationPitch = tree$prevPitch;
    }

    @Redirect(method = "getMouseOver", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;rayTrace(DF)Lnet/minecraft/util/MovingObjectPosition;"))
    private MovingObjectPosition tree$blockRaytrace(Entity entity, double reach, float partialTicks) {
        if (PlayerPatch.on() && EventBus.post(new BlockRaytraceEvent(entity, partialTicks, reach)).isCancelled()) {
            return Minecraft.getMinecraft().objectMouseOver;
        }
        return entity.rayTrace(reach, partialTicks);
    }

    @ModifyVariable(method = "getMouseOver", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/PlayerControllerMP;extendedReach()Z"), name = "d0")
    private double tree$entityReach(double reach) {
        return ReachModule.INSTANCE != null ? ReachModule.INSTANCE.getReach(reach) : reach;
    }
}
