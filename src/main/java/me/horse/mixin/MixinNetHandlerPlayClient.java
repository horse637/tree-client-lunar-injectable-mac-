package me.horse.mixin;

import me.horse.core.Core;
import me.horse.core.module.modules.NoRotate;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Mixin(NetHandlerPlayClient.class)
public abstract class MixinNetHandlerPlayClient {
    @Inject(
        method = "handlePlayerPosLook",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/EntityPlayer;setPositionAndRotation(DDDFF)V"),
        locals = LocalCapture.CAPTURE_FAILSOFT,
        cancellable = true
    )
    private void onHandlePlayerPosLook(
        S08PacketPlayerPosLook packetIn,
        CallbackInfo ci,
        EntityPlayer player,
        double x,
        double y,
        double z,
        float yaw,
        float pitch
    ) {
        NoRotate noRotate = (NoRotate) Core.moduleManager.modules.get(NoRotate.class);
        if (noRotate.isEnabled() && noRotate.handlePosLook(player, x, y, z, yaw, pitch)) {
            ci.cancel();
        }
    }
}
