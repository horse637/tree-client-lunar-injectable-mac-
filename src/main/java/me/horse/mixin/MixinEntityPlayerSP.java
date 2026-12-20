package me.horse.mixin;

import me.horse.Tree;
import me.horse.hook.Hooks;
import me.horse.event.Stage;
import me.horse.event.impl.MotionEvent;
import net.minecraft.util.MovementInput;
import me.horse.core.Core;
import me.horse.core.event.events.LivingUpdateEvent;
import me.horse.core.event.events.MoveInputEvent;
import me.horse.core.event.events.PostUpdateEvent;
import me.horse.core.event.events.RightClickDelayEvent;
import me.horse.core.event.events.UpdateEvent;
import me.horse.core.management.RotationState;
import me.horse.core.module.modules.AntiDebuff;
import me.horse.core.module.modules.KillAura;
import me.horse.core.module.modules.NoSlow;
import me.horse.core.util.RotationUtil;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.potion.Potion;
import net.minecraft.util.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityPlayerSP.class)
public abstract class MixinEntityPlayerSP extends MixinEntityPlayer {
    @Unique
    private float overrideYaw = Float.NaN;
    @Unique
    private float overridePitch = Float.NaN;
    @Unique
    private float savedYaw;
    @Unique
    private float savedPitch;

    @Shadow
    private float lastReportedYaw;
    @Shadow
    private float lastReportedPitch;
    @Shadow
    public float renderArmYaw;
    @Shadow
    public float prevRenderArmYaw;

    @Inject(method = "sendChatMessage", at = @At("HEAD"), cancellable = true)
    private void onSendChatMessage(String message, CallbackInfo ci) {
        if (Hooks.chat(message)) {
            ci.cancel();
        }
    }

    @Inject(method = "onUpdate", at = @At("HEAD"))
    private void onPreUpdate(CallbackInfo ci) {
        if (!this.worldObj.isBlockLoaded(new BlockPos(this.posX, 0.0, this.posZ))) {
            return;
        }
        if (Core.eventManager == null) {
            return;
        }
        me.horse.hook.Hooks.live("UpdateEvent");
        UpdateEvent event = new UpdateEvent(this.lastReportedYaw, this.lastReportedPitch, this.rotationYaw, this.rotationPitch);
        Core.eventManager.call(event);
        RotationState.applyState(event.isRotated() && !this.isRiding(), event.getYaw(), event.getPitch(), event.getMoveYaw(), event.getPriority());
        if (event.isRotated()) {
            this.savedYaw = this.rotationYaw;
            this.savedPitch = this.rotationPitch;
            this.overrideYaw = event.getYaw();
            this.overridePitch = event.getPitch();
        } else {
            this.savedYaw = Float.NaN;
            this.savedPitch = Float.NaN;
            this.overrideYaw = Float.NaN;
            this.overridePitch = Float.NaN;
        }
    }

    @Inject(method = "onUpdate", at = @At("RETURN"))
    private void onPostUpdate(CallbackInfo ci) {
        if (!this.worldObj.isBlockLoaded(new BlockPos(this.posX, 0.0, this.posZ))) {
            return;
        }
        if (!Float.isNaN(this.savedYaw) && !Float.isNaN(this.savedPitch)) {
            this.lastReportedYaw = this.rotationYaw;
            this.lastReportedPitch = this.rotationPitch;
            this.rotationYaw = RotationUtil.wrapAngleDiff(this.savedYaw, this.rotationYaw);
            this.rotationPitch = this.savedPitch;
            this.prevRotationYaw = this.rotationYaw;
            this.prevRotationPitch = this.rotationPitch;
            this.prevRenderArmYaw = this.rotationYaw - (this.renderArmYaw - this.prevRenderArmYaw) * 2.0f;
            this.renderArmYaw = this.rotationYaw;
        }
        if (Core.eventManager != null) {
            Core.eventManager.call(new PostUpdateEvent());
        }
    }

    @Redirect(
        method = "onUpdate",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/entity/EntityPlayerSP;isRiding()Z")
    )
    private boolean redirectIsRidingApplySilentRotation(EntityPlayerSP player) {
        if (!Float.isNaN(this.overrideYaw) && !Float.isNaN(this.overridePitch)) {
            this.rotationYaw = this.overrideYaw;
            this.rotationPitch = this.overridePitch;
        }
        return player.isRiding();
    }

    @Inject(
        method = "onUpdate",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/entity/EntityPlayerSP;onUpdateWalkingPlayer()V")
    )
    private void onBeforeUpdateWalkingPlayer(CallbackInfo ci) {
        if (Core.eventManager != null) {
            Core.eventManager.call(new LivingUpdateEvent());
        }
    }

    @Inject(
        method = "onLivingUpdate",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/entity/AbstractClientPlayer;onLivingUpdate()V")
    )
    private void onMoveInput(CallbackInfo ci) {
        if (Core.eventManager != null) {
            Core.eventManager.call(new MoveInputEvent());
        }
    }

    @Inject(
        method = "onLivingUpdate",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/util/MovementInput;updatePlayerMoveState()V", shift = At.Shift.AFTER)
    )
    private void onAfterUpdateMoveState(CallbackInfo ci) {
        if (Core.eventManager != null) {
            Core.eventManager.call(new RightClickDelayEvent());
        }
    }

    @Redirect(
        method = "onLivingUpdate",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/entity/EntityPlayerSP;isUsingItem()Z")
    )
    private boolean redirectIsUsingItemSlowdown(EntityPlayerSP player) {
        KillAura killAura = (KillAura) Core.moduleManager.modules.get(KillAura.class);
        if (killAura.isBlocking() && killAura.autoBlockNoSlow.getValue()) {
            return false;
        }
        NoSlow noSlow = (NoSlow) Core.moduleManager.modules.get(NoSlow.class);
        if (noSlow.isEnabled() && noSlow.isAnyActive()) {
            return false;
        }
        return player.isUsingItem();
    }

    @Redirect(
        method = "onLivingUpdate",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/entity/EntityPlayerSP;isPotionActive(Lnet/minecraft/potion/Potion;)Z")
    )
    private boolean redirectNauseaCheck(EntityPlayerSP player, Potion potion) {
        if (potion == Potion.confusion && Core.moduleManager != null) {
            AntiDebuff antiDebuff = (AntiDebuff) Core.moduleManager.modules.get(AntiDebuff.class);
            if (antiDebuff.isEnabled() && antiDebuff.nausea.getValue()) {
                return false;
            }
        }
        return ((IAccessorEntityLivingBase) player).tree$getActivePotionsMap().containsKey(potion.id);
    }

    @Shadow
    public MovementInput movementInput;

    @Unique
    private float tree$yaw;
    @Unique
    private float tree$pitch;
    @Unique
    private boolean tree$ground;

    @Inject(method = "onUpdateWalkingPlayer", at = @At("HEAD"))
    private void tree$preMotion(CallbackInfo ci) {
        MotionEvent event = Tree.get().getEventBus().post(new MotionEvent(Stage.PRE, rotationYaw, rotationPitch, onGround));
        tree$yaw = rotationYaw;
        tree$pitch = rotationPitch;
        tree$ground = onGround;
        rotationYaw = event.getYaw();
        rotationPitch = event.getPitch();
        onGround = event.isOnGround();
    }

    @Inject(method = "onUpdateWalkingPlayer", at = @At("RETURN"))
    private void tree$postMotion(CallbackInfo ci) {
        float yaw = rotationYaw;
        float pitch = rotationPitch;
        rotationYaw = tree$yaw;
        rotationPitch = tree$pitch;
        onGround = tree$ground;
        Tree.get().getEventBus().post(new MotionEvent(Stage.POST, yaw, pitch, onGround));
    }

    @Inject(method = "onLivingUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/MovementInput;updatePlayerMoveState()V", shift = At.Shift.AFTER))
    private void tree$moveInput(CallbackInfo ci) {
        MovementInput in = movementInput;
        // vanilla already slowed sneaking input, undo it so modules see raw values
        float scale = in.sneak ? 0.3f : 1;
        me.horse.event.impl.MoveInputEvent event = Tree.get().getEventBus().post(
                new me.horse.event.impl.MoveInputEvent(in.moveForward / scale, in.moveStrafe / scale, in.jump, in.sneak));
        float out = event.sneak ? 0.3f : 1;
        in.moveForward = event.forward * out;
        in.moveStrafe = event.strafe * out;
        in.jump = event.jump;
        in.sneak = event.sneak;
    }
}
