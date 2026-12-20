package me.horse.mixin;

import me.horse.core.Core;
import me.horse.core.module.modules.KeepSprint;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityPlayer.class)
public abstract class MixinEntityPlayer extends MixinEntityLivingBase {
    @ModifyConstant(method = "attackTargetEntityWithCurrentItem", constant = @Constant(doubleValue = 0.6))
    private double modifyAttackSlowdown(double slowdown) {
        if (!Double.isNaN(this.tree$portSlowdown)) {
            slowdown = this.tree$portSlowdown;
        }
        if (Core.moduleManager == null) {
            return slowdown;
        }
        KeepSprint keepSprint = (KeepSprint) Core.moduleManager.modules.get(KeepSprint.class);
        if (keepSprint.isEnabled() && keepSprint.shouldKeepSprint()) {
            return slowdown + (1.0 - slowdown) * (1.0 - keepSprint.slowdown.getValue().doubleValue() / 100.0);
        }
        return slowdown;
    }

    @Unique
    private boolean tree$wasSprinting;
    @Unique
    private double tree$portSlowdown = Double.NaN;

    @Inject(method = "attackTargetEntityWithCurrentItem", at = @At("HEAD"))
    private void tree$preAttack(Entity target, CallbackInfo ci) {
        this.tree$wasSprinting = ((EntityPlayer) (Object) this).isSprinting();
        this.tree$portSlowdown = me.horse.port.mc.PlayerPatch.on() && me.horse.port.mc.Mc.isUser((EntityPlayer) (Object) this)
                ? me.horse.port.mc.PlayerPatch.attackSlowdown() : Double.NaN;
    }

    // other mods redirect the same setSprinting call, so put sprint back afterwards instead
    @Inject(method = "attackTargetEntityWithCurrentItem", at = @At("RETURN"))
    private void tree$postAttack(Entity target, CallbackInfo ci) {
        if (!this.tree$wasSprinting || Core.moduleManager == null) {
            return;
        }
        KeepSprint keepSprint = (KeepSprint) Core.moduleManager.modules.get(KeepSprint.class);
        EntityPlayer self = (EntityPlayer) (Object) this;
        if (keepSprint.isEnabled() && keepSprint.shouldKeepSprint() && !self.isSprinting()) {
            self.setSprinting(true);
        }
    }
}
