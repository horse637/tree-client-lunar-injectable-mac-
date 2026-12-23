package me.horse.mixin.port;

import me.horse.port.event.EventBus;
import me.horse.port.event.HotbarItemRenderEvent;
import me.horse.port.mc.PlayerPatch;
import net.minecraft.client.gui.GuiIngame;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GuiIngame.class, priority = 1010)
public abstract class PortGuiIngame {
    @Inject(method = "renderHotbarItem", at = @At("HEAD"))
    private void tree$hotbarItem(int slot, int x, int y, float partialTicks, EntityPlayer player, CallbackInfo ci) {
        if (PlayerPatch.on() && player.inventory.mainInventory[slot] != null) EventBus.post(new HotbarItemRenderEvent(slot, x, y));
    }
}
