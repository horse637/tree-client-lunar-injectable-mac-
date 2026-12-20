package me.horse.mixin.port;

import me.horse.port.mc.Mc;
import me.horse.port.mc.PlayerPatch;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = InventoryPlayer.class, priority = 1010)
public abstract class PortInventoryPlayer {
    // held item follows the slot the server thinks we're holding
    @Inject(method = "getCurrentItem", at = @At("HEAD"), cancellable = true)
    private void tree$held(CallbackInfoReturnable<ItemStack> cir) {
        if (!PlayerPatch.on()) return;
        InventoryPlayer inv = (InventoryPlayer) (Object) this;
        int slot = Mc.heldSlot(inv);
        cir.setReturnValue(slot >= 0 && slot < 9 ? inv.mainInventory[slot] : null);
    }
}
