package me.horse.mixin.port;

import me.horse.port.event.EventBus;
import me.horse.port.event.MoveHeadingEvent;
import me.horse.port.mc.EntityPatch;
import me.horse.port.mc.Mc;
import me.horse.port.mc.PlayerPatch;
import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = EntityLivingBase.class, priority = 1010)
public abstract class PortEntityLivingBase {
    @Unique private boolean tree$gated;
    @Unique private boolean tree$ground;
    @Unique private int tree$ticks;

    @Unique
    private EntityLivingBase tree$self() {
        return (EntityLivingBase) (Object) this;
    }

    @Inject(method = "onEntityUpdate", at = @At("HEAD"))
    private void tree$hurtTime(CallbackInfo ci) {
        EntityLivingBase e = tree$self();
        e.tree$previousHurtTime = e.hurtTime;
    }

    @Inject(method = "jump", at = @At("HEAD"), cancellable = true)
    private void tree$jump(CallbackInfo ci) {
        EntityLivingBase e = tree$self();
        if (!PlayerPatch.on() || !Mc.isUser(e)) return;
        ci.cancel();
        EntityPatch.jump(e);
    }

    // jump gate runs right where vanilla reads isJumping, the vanilla check then sees our answer
    @Inject(method = "onLivingUpdate", at = @At(value = "FIELD", target = "Lnet/minecraft/entity/EntityLivingBase;isJumping:Z", opcode = 180, ordinal = 0))
    private void tree$jumpGate(CallbackInfo ci) {
        EntityLivingBase e = tree$self();
        tree$gated = false;
        if (!PlayerPatch.on() || !Mc.isUser(e) || !e.isJumping || e.isInWater() || e.isInLava()) return;
        tree$gated = true;
        tree$ground = e.onGround;
        tree$ticks = e.jumpTicks;
        boolean jump = EntityPatch.canJump(e);
        e.onGround = jump;
        e.jumpTicks = jump ? 0 : 1;
    }

    @Inject(method = "onLivingUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLivingBase;moveEntityWithHeading(FF)V"))
    private void tree$jumpGateEnd(CallbackInfo ci) {
        if (!tree$gated) return;
        EntityLivingBase e = tree$self();
        tree$gated = false;
        e.onGround = tree$ground;
        if (e.jumpTicks != 10) e.jumpTicks = tree$ticks;
    }

    @Inject(method = "moveEntityWithHeading", at = @At("HEAD"))
    private void tree$moveHeading(float strafe, float forward, CallbackInfo ci) {
        EntityLivingBase e = tree$self();
        if (PlayerPatch.on() && Mc.isUser(e) && e.isServerWorld()) {
            EventBus.post(new MoveHeadingEvent(strafe, forward));
        }
    }
}
