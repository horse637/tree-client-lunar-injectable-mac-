package me.horse.mixin.port;

import me.horse.port.mc.NetHandlerPatch;
import me.horse.port.mc.PlayerPatch;
import net.minecraft.client.multiplayer.GuiConnecting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GuiConnecting.class, priority = 1010)
public abstract class PortGuiConnecting {
    @Inject(method = "connect", at = @At("HEAD"))
    private void tree$connect(String ip, int port, CallbackInfo ci) {
        if (PlayerPatch.on()) NetHandlerPatch.connecting(ip, port);
    }
}
