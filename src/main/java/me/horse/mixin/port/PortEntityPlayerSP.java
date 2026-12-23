package me.horse.mixin.port;

import me.horse.port.mc.PlayerPatch;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.network.Packet;
import net.minecraft.util.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = EntityPlayerSP.class, priority = 1010)
public abstract class PortEntityPlayerSP {
    private EntityPlayerSP tree$self() {
        return (EntityPlayerSP) (Object) this;
    }

    private boolean tree$loaded() {
        EntityPlayerSP p = tree$self();
        return p.worldObj.isBlockLoaded(new BlockPos(p.posX, 0.0D, p.posZ));
    }

    @Inject(method = "onUpdate", at = @At("HEAD"), cancellable = true)
    private void tree$preUpdate(CallbackInfo ci) {
        if (!PlayerPatch.on() || !tree$loaded()) return;
        if (PlayerPatch.preUpdate(tree$self())) {
            ci.cancel();
            PlayerPatch.slotSpoofTail();
        }
    }

    @Inject(method = "onUpdate", at = @At("RETURN"))
    private void tree$postUpdate(CallbackInfo ci) {
        if (!PlayerPatch.on()) return;
        if (tree$loaded()) PlayerPatch.postUpdate(tree$self());
        PlayerPatch.slotSpoofTail();
    }

    @Inject(method = "onLivingUpdate", at = @At("HEAD"))
    private void tree$livingHead(CallbackInfo ci) {
        if (PlayerPatch.on()) PlayerPatch.livingHead(tree$self());
    }

    // hooked at the call, not inside MovementInputFromOptions, since other mods replace that whole method
    @Inject(method = "onLivingUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/MovementInput;updatePlayerMoveState()V", shift = At.Shift.AFTER))
    private void tree$input(CallbackInfo ci) {
        if (PlayerPatch.on()) PlayerPatch.movementInput(tree$self().movementInput);
    }

    // riding skips onUpdateWalkingPlayer, so its two packets carry the motion events
    @Redirect(method = "onUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/NetHandlerPlayClient;addToSendQueue(Lnet/minecraft/network/Packet;)V", ordinal = 0))
    private void tree$ridingLook(NetHandlerPlayClient net, Packet<?> packet) {
        if (PlayerPatch.on()) PlayerPatch.ridingMotion(tree$self());
        else net.addToSendQueue(packet);
    }

    @Redirect(method = "onUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/NetHandlerPlayClient;addToSendQueue(Lnet/minecraft/network/Packet;)V", ordinal = 1))
    private void tree$ridingInput(NetHandlerPlayClient net, Packet<?> packet) {
        if (!PlayerPatch.on()) net.addToSendQueue(packet);
    }

    @Inject(method = "onLivingUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/entity/EntityPlayerSP;getFoodStats()Lnet/minecraft/util/FoodStats;", ordinal = 0))
    private void tree$sprint(CallbackInfo ci) {
        if (PlayerPatch.on()) PlayerPatch.sprint(tree$self());
    }

    // vanilla's own sprint toggles, the engine already decided above
    @Redirect(method = "onLivingUpdate",
            slice = @Slice(
                    from = @At(value = "INVOKE", target = "Lnet/minecraft/client/entity/EntityPlayerSP;getFoodStats()Lnet/minecraft/util/FoodStats;"),
                    to = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/PlayerControllerMP;isSpectatorMode()Z")),
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/entity/EntityPlayerSP;setSprinting(Z)V"))
    private void tree$vanillaSprint(EntityPlayerSP p, boolean sprinting) {
        if (!PlayerPatch.on()) p.setSprinting(sprinting);
    }

    @Redirect(method = "onLivingUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/entity/EntityPlayerSP;pushOutOfBlocks(DDD)Z"))
    private boolean tree$pushOut(EntityPlayerSP p, double x, double y, double z) {
        return (!PlayerPatch.on() || PlayerPatch.pushOutAllowed()) && p.pushOutOfBlocks(x, y, z);
    }

    @Inject(method = "updateEntityActionState", at = @At("RETURN"))
    private void tree$armYaw(CallbackInfo ci) {
        if (PlayerPatch.on()) PlayerPatch.armYaw(tree$self());
    }
}
