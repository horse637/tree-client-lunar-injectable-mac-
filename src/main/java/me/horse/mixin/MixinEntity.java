package me.horse.mixin;

import me.horse.core.Core;
import me.horse.core.event.events.KnockbackEvent;
import me.horse.core.event.events.SafeWalkEvent;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class MixinEntity {
    @Shadow
    public World worldObj;
    @Shadow
    public double posX;
    @Shadow
    public double posY;
    @Shadow
    public double posZ;
    @Shadow
    public double motionX;
    @Shadow
    public double motionY;
    @Shadow
    public double motionZ;
    @Shadow
    public float rotationYaw;
    @Shadow
    public float rotationPitch;
    @Shadow
    public float prevRotationYaw;
    @Shadow
    public float prevRotationPitch;
    @Shadow
    public boolean onGround;

    @Shadow
    public boolean isRiding() {
        return false;
    }

    @Inject(method = "setVelocity", at = @At("HEAD"), cancellable = true)
    private void onSetVelocity(double x, double y, double z, CallbackInfo ci) {
        if ((Entity) (Object) this instanceof EntityPlayerSP && Core.eventManager != null) {
            KnockbackEvent event = new KnockbackEvent(x, y, z);
            Core.eventManager.call(event);
            if (event.isCancelled()) {
                ci.cancel();
                this.motionX = event.getX();
                this.motionY = event.getY();
                this.motionZ = event.getZ();
            }
        }
    }

    @Inject(method = "setAngles", at = @At("HEAD"), cancellable = true)
    private void onSetAngles(CallbackInfo ci) {
        if ((Entity) (Object) this instanceof EntityPlayerSP && Core.rotationManager != null && Core.rotationManager.isMouseLocked()) {
            ci.cancel();
        }
    }

    @ModifyVariable(method = "moveEntity", ordinal = 0, at = @At("STORE"), name = "flag")
    private boolean modifySafeWalkFlag(boolean safeWalk) {
        if ((Entity) (Object) this instanceof EntityPlayerSP && Core.eventManager != null) {
            SafeWalkEvent event = new SafeWalkEvent(safeWalk);
            Core.eventManager.call(event);
            return event.isSafeWalk();
        }
        return safeWalk;
    }
}
