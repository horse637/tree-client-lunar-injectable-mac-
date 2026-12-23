package me.horse.mixin.port;

import me.horse.port.event.DisconnectTeardownEvent;
import me.horse.port.event.EventBus;
import me.horse.port.event.ScreenEventPhase;
import me.horse.port.mc.PlayerPatch;
import net.minecraft.client.network.NetHandlerLoginClient;
import net.minecraft.util.IChatComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = NetHandlerLoginClient.class, priority = 1010)
public abstract class PortNetHandlerLoginClient {
    @Inject(method = "onDisconnect", at = @At("RETURN"))
    private void tree$disconnected(IChatComponent reason, CallbackInfo ci) {
        if (PlayerPatch.on()) EventBus.post(new DisconnectTeardownEvent(ScreenEventPhase.CONNECTING, reason));
    }
}
