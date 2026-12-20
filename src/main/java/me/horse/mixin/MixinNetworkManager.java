package me.horse.mixin;

import io.netty.channel.ChannelHandlerContext;
import io.netty.util.concurrent.GenericFutureListener;
import java.util.concurrent.Future;
import me.horse.core.Core;
import me.horse.hook.PacketInterceptor;
import me.horse.core.event.events.PacketReceiveSyncEvent;
import me.horse.core.event.events.ReceivePacketEvent;
import me.horse.core.event.events.SendPacketEvent;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.INetHandlerPlayClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NetworkManager.class)
public abstract class MixinNetworkManager {
    @Inject(method = "channelActive", at = @At("RETURN"))
    private void onChannelActive(ChannelHandlerContext context, CallbackInfo ci) {
        PacketInterceptor.inject(context.pipeline());
    }

    @Inject(method = "channelRead0*", at = @At("HEAD"), cancellable = true)
    @SuppressWarnings("unchecked")
    private void onChannelRead0(ChannelHandlerContext context, Packet<?> packet, CallbackInfo ci) {
        if (packet.getClass().getName().startsWith("net.minecraft.network.play.client")) {
            return;
        }
        if (Core.eventManager == null || Core.lagManager == null) {
            return;
        }
        Core.eventManager.call(new PacketReceiveSyncEvent(packet));
        if (Core.lagManager.handlePacket((Packet<INetHandlerPlayClient>) packet)) {
            ci.cancel();
            return;
        }
        ReceivePacketEvent event = new ReceivePacketEvent(packet);
        Core.eventManager.call(event);
        if (event.isCancelled()) {
            ci.cancel();
        }
    }

    @Inject(method = "sendPacket(Lnet/minecraft/network/Packet;)V", at = @At("HEAD"), cancellable = true)
    private void onSendPacket(Packet<?> packet, CallbackInfo ci) {
        if (packet.getClass().getName().startsWith("net.minecraft.network.play.server")) {
            return;
        }
        if (Core.eventManager == null || Core.packetStateTracker == null || Core.blinkManager == null || Core.lagRangeManager == null) {
            return;
        }
        SendPacketEvent event = new SendPacketEvent(packet);
        Core.eventManager.call(event);
        if (event.isCancelled()) {
            ci.cancel();
            return;
        }
        if (Core.lagRangeManager.isFlushing()) {
            return;
        }
        if (!Core.blinkManager.isFlushing()) {
            Core.packetStateTracker.onPacket(packet);
            if (Core.blinkManager.offerPacket(packet)) {
                ci.cancel();
                return;
            }
        }
        if (Core.lagRangeManager.shouldLagPacket(packet)) {
            ci.cancel();
        }
    }

    @Inject(
        method = "sendPacket(Lnet/minecraft/network/Packet;Lio/netty/util/concurrent/GenericFutureListener;[Lio/netty/util/concurrent/GenericFutureListener;)V",
        at = @At("HEAD"),
        cancellable = true
    )
    private void onSendPacketNoEvent(
        Packet<?> packet,
        GenericFutureListener<? extends Future<? super Void>> listener,
        GenericFutureListener<? extends Future<? super Void>>[] listeners,
        CallbackInfo ci
    ) {
        if (packet.getClass().getName().startsWith("net.minecraft.network.play.server")) {
            return;
        }
        if (Core.packetStateTracker == null || Core.blinkManager == null || Core.lagRangeManager == null) {
            return;
        }
        if (Core.lagRangeManager.isFlushing()) {
            return;
        }
        if (!Core.blinkManager.isFlushing()) {
            Core.packetStateTracker.onPacket(packet);
            if (Core.blinkManager.offerPacket(packet)) {
                ci.cancel();
                return;
            }
        }
        if (Core.lagRangeManager.shouldLagPacket(packet)) {
            ci.cancel();
        }
    }
}
