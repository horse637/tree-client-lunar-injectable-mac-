package me.horse.mixin.port;

import me.horse.port.event.EventBus;
import me.horse.port.event.ItemUseDurationEvent;
import me.horse.port.event.MiningFatigueEvent;
import me.horse.port.event.SprintEvent;
import me.horse.port.event.SprintState;
import me.horse.port.mc.Mc;
import me.horse.port.mc.PlayerPatch;
import me.horse.port.module.impl.combat.autoblock.mode.PredictiveAutoBlockMode;
import me.horse.port.module.impl.movement.noslowdown.SwapNoSlowMode;
import me.horse.port.module.impl.player.fastuse.FastUseModule;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = EntityPlayer.class, priority = 1010)
public abstract class PortEntityPlayer {
    @Unique
    private EntityPlayer tree$self() {
        return (EntityPlayer) (Object) this;
    }

    @Inject(method = "onUpdate", at = @At("RETURN"))
    private void tree$groundTicks(CallbackInfo ci) {
        EntityPlayer p = tree$self();
        if (p.onGround) {
            ++p.tree$onGroundTicks;
            p.tree$offGroundTicks = 0;
        } else {
            ++p.tree$offGroundTicks;
            p.tree$onGroundTicks = 0;
        }
        double dx = p.posX - p.prevPosX;
        double dz = p.posZ - p.prevPosZ;
        p.tree$lastDistance = Math.sqrt(dx * dx + dz * dz);
    }

    @Inject(method = "onLivingUpdate", at = @At("RETURN"))
    private void tree$groundY(CallbackInfo ci) {
        EntityPlayer p = tree$self();
        if (p.onGround) p.tree$lastGroundY = p.posY;
    }

    @Inject(method = "getItemInUseCount", at = @At("HEAD"), cancellable = true)
    private void tree$useCount(CallbackInfoReturnable<Integer> cir) {
        EntityPlayer p = tree$self();
        if (!PlayerPatch.on() || !Mc.isUser(p)) return;
        ItemUseDurationEvent event = new ItemUseDurationEvent(p.itemInUseCount);
        PredictiveAutoBlockMode pab = PredictiveAutoBlockMode.INSTANCE;
        if (pab != null && pab.isEnabled() && pab.fakeBlocking) event.useDuration = 72000;
        EventBus.post(event);
        SwapNoSlowMode swap = SwapNoSlowMode.INSTANCE;
        if (swap != null && swap.isActive() && swap.blocking) event.useDuration = 72000;
        cir.setReturnValue(event.useDuration);
    }

    @Redirect(method = "getToolDigEfficiency", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/EntityPlayer;isPotionActive(Lnet/minecraft/potion/Potion;)Z"))
    private boolean tree$fatigue(EntityPlayer p, Potion potion) {
        boolean active = p.isPotionActive(potion);
        if (active && potion == Potion.digSlowdown && PlayerPatch.on() && Mc.isUser(p)
                && EventBus.post(new MiningFatigueEvent()).isCancelled()) {
            return false;
        }
        return active;
    }

    @Inject(method = "getToolDigEfficiency", at = @At("RETURN"), cancellable = true)
    private void tree$digMultiplier(CallbackInfoReturnable<Float> cir) {
        if (!PlayerPatch.on() || !Mc.isUser(tree$self())) return;
        FastUseModule fu = FastUseModule.INSTANCE;
        if (fu != null && fu.blockBreaking != null) cir.setReturnValue(cir.getReturnValue() * fu.blockBreaking.getMultiplier());
    }

    @Inject(method = "getAIMoveSpeed", at = @At("HEAD"))
    private void tree$slowness(CallbackInfoReturnable<Float> cir) {
        EntityPlayer p = tree$self();
        if (!PlayerPatch.on() || !Mc.isUser(p)) return;
        if (!EventBus.post(new SprintEvent(SprintState.SLOWNESS)).isCancelled()) return;
        IAttributeInstance attr = ((EntityLivingBase) p).getEntityAttribute(SharedMonsterAttributes.movementSpeed);
        for (AttributeModifier modifier : attr.func_111122_c()) {
            if (modifier.getOperation() == 2 && modifier.getAmount() < 0.0D) {
                attr.removeModifier(modifier);
                break;
            }
        }
    }

    // client side vanilla never finishes eating on its own, the pingless mode does
    @Inject(method = "onUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLivingBase;onUpdate()V"))
    private void tree$eatDone(CallbackInfo ci) {
        EntityPlayer p = tree$self();
        if (!PlayerPatch.on() || !Mc.isUser(p) || p.itemInUse == null || p.itemInUseCount != 0) return;
        FastUseModule fu = FastUseModule.INSTANCE;
        if (fu != null && fu.isEnabled() && fu.eating.getActiveMode() == FastUseModule.EatingMode.PINGLESS) p.onItemUseFinish();
    }
}
