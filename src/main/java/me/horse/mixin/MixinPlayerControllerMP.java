package me.horse.mixin;

import me.horse.Tree;
import me.horse.event.impl.AttackEvent;
import me.horse.event.impl.PlaceEvent;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.entity.Entity;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.Vec3;
import me.horse.core.Core;
import me.horse.core.event.events.CancelUseEvent;
import me.horse.core.event.events.WindowClickEvent;
import net.minecraft.client.multiplayer.PlayerControllerMP;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerControllerMP.class)
public abstract class MixinPlayerControllerMP {
    @Inject(method = "windowClick", at = @At("HEAD"), cancellable = true)
    private void onWindowClick(
        int windowId,
        int slotId,
        int mouseButtonClicked,
        int mode,
        EntityPlayer playerIn,
        CallbackInfoReturnable<ItemStack> cir
    ) {
        if (Core.eventManager == null) {
            return;
        }
        WindowClickEvent event = new WindowClickEvent(windowId, slotId, mouseButtonClicked, mode);
        Core.eventManager.call(event);
        if (event.isCancelled()) {
            cir.cancel();
        }
    }

    @Inject(method = "onStoppedUsingItem", at = @At("HEAD"), cancellable = true)
    private void onStoppedUsingItem(CallbackInfo ci) {
        if (Core.eventManager == null) {
            return;
        }
        CancelUseEvent event = new CancelUseEvent();
        Core.eventManager.call(event);
        if (event.isCancelled()) {
            ci.cancel();
        }
    }

    @Inject(method = "attackEntity", at = @At("HEAD"), cancellable = true)
    private void tree$attack(EntityPlayer player, Entity target, CallbackInfo ci) {
        if (Tree.get().getEventBus().post(new AttackEvent(target)).isCancelled()) ci.cancel();
    }

    @Inject(method = "onPlayerRightClick", at = @At("HEAD"), cancellable = true)
    private void tree$place(EntityPlayerSP player, WorldClient world, ItemStack stack, BlockPos pos, EnumFacing side, Vec3 hit,
                            CallbackInfoReturnable<Boolean> cir) {
        PlaceEvent e = new PlaceEvent(pos, side, hit);
        Tree.get().getEventBus().post(e);
        if (e.isCancelled()) cir.setReturnValue(false);
    }
}
