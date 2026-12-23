package me.horse.mixin.port;

import me.horse.port.util.anticheat.ServerTracker;
import me.horse.port.module.impl.player.breaker.BreakerModule;
import me.horse.port.module.impl.combat.AutoClickerModule;
import me.horse.port.Engine;
import me.horse.port.event.AttackEntityEvent;
import me.horse.port.event.BlockBreakEvent;
import me.horse.port.event.BlockBreakProgressEvent;
import me.horse.port.event.ControllerUpdatePhaseEvent;
import me.horse.port.event.EventBus;
import me.horse.port.event.ItemPlacementAttemptEvent;
import me.horse.port.event.ItemUseNotificationEvent;
import me.horse.port.mc.PlayerPatch;
import me.horse.port.module.impl.player.fastuse.feature.BlockBreakingFeature;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.multiplayer.PlayerControllerMP;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = PlayerControllerMP.class, priority = 1010)
public abstract class PortPlayerController {
    private static void tree$broke(BlockPos pos) {
        EventBus.post(new BlockBreakEvent(pos));
        if (BlockBreakingFeature.INSTANCE != null && BlockBreakingFeature.INSTANCE.isActive()) BlockBreakingFeature.INSTANCE.updateHitDelay();
    }

    @Inject(method = "clickBlock", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/PlayerControllerMP;onPlayerDestroyBlock(Lnet/minecraft/util/BlockPos;Lnet/minecraft/util/EnumFacing;)Z"))
    private void tree$instantBreak(BlockPos pos, EnumFacing side, CallbackInfoReturnable<Boolean> cir) {
        if (!PlayerPatch.on()) return;
        ((PlayerControllerMP) (Object) this).tree$blockBreakingTicks = 0;
        tree$broke(pos);
    }

    @Redirect(method = "onPlayerDamageBlock", at = @At(value = "FIELD", target = "Lnet/minecraft/client/multiplayer/PlayerControllerMP;curBlockDamageMP:F", opcode = 181, ordinal = 0))
    private void tree$progress(PlayerControllerMP pc, float value, BlockPos pos, EnumFacing side) {
        if (PlayerPatch.on()) {
            float strength = value - pc.curBlockDamageMP;
            value = EventBus.post(new BlockBreakProgressEvent(pos, strength, value)).damage;
            ++pc.tree$blockBreakingTicks;
        }
        pc.curBlockDamageMP = value;
    }

    // three writes: the countdown, the creative break and the survival break
    @Redirect(method = "onPlayerDamageBlock", at = @At(value = "FIELD", target = "Lnet/minecraft/client/multiplayer/PlayerControllerMP;blockHitDelay:I", opcode = 181, ordinal = 0))
    private void tree$countdown(PlayerControllerMP pc, int value) {
        BlockBreakingFeature breaking = BlockBreakingFeature.INSTANCE;
        // forced tick mode counts down on its own
        if (PlayerPatch.on() && breaking != null && breaking.isActive() && breaking.hitDelay.getValue() == BlockBreakingFeature.HitDelayMode.FORCE_TICK) return;
        pc.blockHitDelay = value;
    }

    @Inject(method = "onPlayerDamageBlock", at = @At(value = "FIELD", target = "Lnet/minecraft/client/multiplayer/PlayerControllerMP;blockHitDelay:I", opcode = 181, ordinal = 1, shift = At.Shift.AFTER))
    private void tree$creativeBreak(BlockPos pos, EnumFacing side, CallbackInfoReturnable<Boolean> cir) {
        if (PlayerPatch.on()) tree$broke(pos);
    }

    @Inject(method = "onPlayerDamageBlock", at = @At(value = "FIELD", target = "Lnet/minecraft/client/multiplayer/PlayerControllerMP;blockHitDelay:I", opcode = 181, ordinal = 2, shift = At.Shift.AFTER))
    private void tree$broken(BlockPos pos, EnumFacing side, CallbackInfoReturnable<Boolean> cir) {
        if (!PlayerPatch.on()) return;
        ((PlayerControllerMP) (Object) this).tree$blockBreakingTicks = 0;
        tree$broke(pos);
    }

    // swapping items normally restarts the break
    @Inject(method = "isHittingPosition", at = @At("RETURN"), cancellable = true)
    private void tree$keepBreaking(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (!PlayerPatch.on() || cir.getReturnValue() || !pos.equals(((PlayerControllerMP) (Object) this).currentBlock)) return;
        BreakerModule breaker = BreakerModule.INSTANCE;
        BlockBreakingFeature breaking = BlockBreakingFeature.INSTANCE;
        if (breaker != null && breaker.isEnabled() && breaker.handler != null && breaker.handler.target != null && pos.equals(breaker.handler.target.pos)
                || breaking != null && breaking.isActive() && breaking.noSwapReset.isEnabled() && !breaking.noSwapReset.isHidden()) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "windowClick", at = @At("HEAD"))
    private void tree$windowClick(int window, int slot, int button, int mode, EntityPlayer player, CallbackInfoReturnable<ItemStack> cir) {
        AutoClickerModule clicker = AutoClickerModule.INSTANCE;
        if (PlayerPatch.on() && clicker != null && clicker.isEnabled() && clicker.handlingMouseInput
                && ServerTracker.INSTANCE != null && ServerTracker.INSTANCE.field56 != null) ServerTracker.INSTANCE.field56.highlight(slot);
    }

    @Inject(method = "updateController", at = @At("HEAD"))
    private void tree$updatePre(CallbackInfo ci) {
        if (PlayerPatch.on()) EventBus.post(new ControllerUpdatePhaseEvent(true));
    }

    @Inject(method = "updateController", at = @At("RETURN"))
    private void tree$updatePost(CallbackInfo ci) {
        if (PlayerPatch.on()) EventBus.post(new ControllerUpdatePhaseEvent(false));
    }

    @Redirect(method = "syncCurrentPlayItem", at = @At(value = "FIELD", target = "Lnet/minecraft/entity/player/InventoryPlayer;currentItem:I", opcode = 180))
    private int tree$syncSlot(InventoryPlayer inv) {
        return Engine.slotSpoofer != null ? Engine.slotSpoofer.resolveSlot(inv.currentItem) : inv.currentItem;
    }

    @Inject(method = "onPlayerRightClick", at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;onItemUse(Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/world/World;Lnet/minecraft/util/BlockPos;Lnet/minecraft/util/EnumFacing;FFF)Z", ordinal = 1))
    private void tree$place(EntityPlayerSP player, WorldClient world, ItemStack stack, BlockPos pos, EnumFacing side, Vec3 hit, CallbackInfoReturnable<Boolean> cir) {
        if (!PlayerPatch.on()) return;
        EventBus.post(new ItemPlacementAttemptEvent(stack));
        EventBus.post(new ItemUseNotificationEvent(stack, pos, side));
    }

    @Inject(method = "sendUseItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/NetHandlerPlayClient;addToSendQueue(Lnet/minecraft/network/Packet;)V", ordinal = 0))
    private void tree$use(EntityPlayer player, World world, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (PlayerPatch.on()) EventBus.post(new ItemUseNotificationEvent(stack, null, EnumFacing.DOWN));
    }

    @Inject(method = "attackEntity", at = @At("HEAD"))
    private void tree$attackPre(EntityPlayer player, Entity target, CallbackInfo ci) {
        if (PlayerPatch.on()) EventBus.post(new AttackEntityEvent(target, true));
    }

    @Inject(method = "attackEntity", at = @At("RETURN"))
    private void tree$attackPost(EntityPlayer player, Entity target, CallbackInfo ci) {
        if (PlayerPatch.on()) EventBus.post(new AttackEntityEvent(target, false));
    }
}
