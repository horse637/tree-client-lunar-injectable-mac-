package me.horse.mixin.port;

import me.horse.port.event.DisconnectTeardownEvent;
import me.horse.port.event.EventBus;
import me.horse.port.event.ScreenEventPhase;
import me.horse.port.mc.PlayerPatch;
import net.minecraft.client.multiplayer.WorldClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = WorldClient.class, priority = 1010)
public abstract class PortWorldClient {
    @Inject(method = "sendQuittingDisconnectingPacket", at = @At("HEAD"))
    private void tree$quit(CallbackInfo ci) {
        if (PlayerPatch.on()) EventBus.post(new DisconnectTeardownEvent(ScreenEventPhase.USER, null));
    }
}
