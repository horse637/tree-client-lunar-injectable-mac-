package me.horse.mixin.port;

import me.horse.port.mc.EntityPatch;
import me.horse.port.mc.EntityRendererPatch;
import me.horse.port.mc.Mc;
import me.horse.port.mc.PlayerPatch;
import me.horse.port.rotation.handler.RenderRotationTracker;
import me.horse.port.rotation.handler.RotationHandler;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Entity.class, priority = 1010)
public abstract class PortEntity {
    @Unique private double tree$reqX, tree$reqZ, tree$startX, tree$startZ;
    @Unique private boolean tree$stepDone;
    @Unique private float tree$step;

    @Unique
    private Entity tree$self() {
        return (Entity) (Object) this;
    }

    @Unique private static boolean tree$inner;

    // move event + web slowdown; when either changes the motion, move again with the new values
    @Inject(method = "moveEntity", at = @At("HEAD"), cancellable = true)
    private void tree$move(double x, double y, double z, CallbackInfo ci) {
        Entity e = tree$self();
        tree$stepDone = false;
        tree$startX = e.getEntityBoundingBox().minX;
        tree$startZ = e.getEntityBoundingBox().minZ;
        tree$reqX = x;
        tree$reqZ = z;
        if (tree$inner || !PlayerPatch.on() || !Mc.isUser(e)) return;
        double[] m = PlayerPatch.move(x, y, z);
        boolean web = !e.noClip && e.isInWeb;
        if (web) {
            e.isInWeb = false;
            m = EntityPatch.web(m[0], m[1], m[2]);
            e.motionX = 0.0D;
            e.motionY = 0.0D;
            e.motionZ = 0.0D;
        }
        if (!web && m[0] == x && m[1] == y && m[2] == z) return;
        ci.cancel();
        tree$inner = true;
        try {
            e.moveEntity(m[0], m[1], m[2]);
        } finally {
            tree$inner = false;
        }
    }

    @Redirect(method = "moveEntity", at = @At(value = "FIELD", target = "Lnet/minecraft/entity/Entity;stepHeight:F", opcode = 180))
    private float tree$stepHeight(Entity e) {
        if (!PlayerPatch.on() || !Mc.isUser(e)) return e.stepHeight;
        if (tree$stepDone) return tree$step;
        AxisAlignedBB box = e.getEntityBoundingBox();
        double movedX = box.minX - tree$startX;
        double movedZ = box.minZ - tree$startZ;
        if (Math.abs(movedX - tree$reqX) < 1.0E-7 && Math.abs(movedZ - tree$reqZ) < 1.0E-7) return e.stepHeight;
        tree$stepDone = true;
        tree$step = EntityPatch.step(e.stepHeight);
        return tree$step;
    }

    @Inject(method = "moveFlying", at = @At("HEAD"), cancellable = true)
    private void tree$moveFlying(float strafe, float forward, float friction, CallbackInfo ci) {
        Entity e = tree$self();
        if (!PlayerPatch.on() || !Mc.isUser(e)) return;
        ci.cancel();
        EntityPatch.moveFlying(e, strafe, forward, friction);
    }

    @Inject(method = "setAngles", at = @At("HEAD"), cancellable = true)
    private void tree$setAngles(float yaw, float pitch, CallbackInfo ci) {
        Entity e = tree$self();
        if (!PlayerPatch.on() || !(e instanceof EntityPlayerSP)) return;
        if (EntityRendererPatch.turned) {
            ci.cancel();
            return;
        }
        if (!RotationHandler.INSTANCE.field19) return;
        // rotation handler is driving pitch past the clamp
        ci.cancel();
        float f = e.rotationPitch;
        float f1 = e.rotationYaw;
        e.rotationYaw = (float) (e.rotationYaw + yaw * 0.15D);
        e.rotationPitch = (float) (e.rotationPitch - pitch * 0.15D);
        e.prevRotationPitch += e.rotationPitch - f;
        e.prevRotationYaw += e.rotationYaw - f1;
    }

    @Inject(method = "setRotation", at = @At("RETURN"))
    private void tree$setRotation(float yaw, float pitch, CallbackInfo ci) {
        if (tree$self() instanceof EntityPlayerSP) RenderRotationTracker.INSTANCE.rotation = null;
    }

    @Inject(method = "setLocationAndAngles", at = @At("RETURN"))
    private void tree$setLocationAndAngles(double x, double y, double z, float yaw, float pitch, CallbackInfo ci) {
        if (tree$self() instanceof EntityPlayerSP) RenderRotationTracker.INSTANCE.rotation = null;
    }
}
