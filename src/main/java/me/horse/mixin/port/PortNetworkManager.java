package me.horse.mixin.port;

import io.netty.channel.ChannelHandlerContext;
import io.netty.util.concurrent.Future;
import io.netty.util.concurrent.GenericFutureListener;
import me.horse.port.mc.NetPatch;
import net.minecraft.network.INetHandler;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = NetworkManager.class, priority = 1010)
public abstract class PortNetworkManager {
    // after every other mod looked at the packet, hand it to the engine instead of processing right away
    @SuppressWarnings("rawtypes")
    @Redirect(method = "channelRead0(Lio/netty/channel/ChannelHandlerContext;Lnet/minecraft/network/Packet;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/network/Packet;processPacket(Lnet/minecraft/network/INetHandler;)V"))
    private void tree$receive(Packet packet, INetHandler handler) {
        NetPatch.receive((NetworkManager) (Object) this, packet, handler);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    @Redirect(method = "sendPacket(Lnet/minecraft/network/Packet;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/network/NetworkManager;dispatchPacket(Lnet/minecraft/network/Packet;[Lio/netty/util/concurrent/GenericFutureListener;)V"))
    private void tree$send(NetworkManager net, Packet packet, GenericFutureListener[] listeners) {
        Packet out = NetPatch.send(net, packet);
        if (out != null) NetPatch.dispatch(net, out, listeners);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    @Redirect(method = "sendPacket(Lnet/minecraft/network/Packet;Lio/netty/util/concurrent/GenericFutureListener;[Lio/netty/util/concurrent/GenericFutureListener;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/network/NetworkManager;dispatchPacket(Lnet/minecraft/network/Packet;[Lio/netty/util/concurrent/GenericFutureListener;)V"))
    private void tree$sendWithListeners(NetworkManager net, Packet packet, GenericFutureListener[] listeners) {
        Packet out = NetPatch.send(net, packet);
        if (out != null) NetPatch.dispatch(net, out, listeners);
    }
}
