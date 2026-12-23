package me.horse.port.mc;

import io.netty.util.concurrent.Future;
import io.netty.util.concurrent.GenericFutureListener;
import java.util.concurrent.atomic.AtomicReference;
import me.horse.port.Engine;
import me.horse.port.event.DirectionalPacketEvent;
import me.horse.port.event.EventBus;
import me.horse.port.event.LowLevelPacketReceiveEvent;
import me.horse.port.event.LowLevelPacketSendEvent;
import me.horse.port.game.packet.InboundPacketQueue;
import me.horse.port.game.packet.PacketTransform;
import net.minecraft.network.EnumConnectionState;
import net.minecraft.network.EnumPacketDirection;
import net.minecraft.network.INetHandler;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.ThreadQuickExitException;

// the engine's packet flow: events, held queues and transforms
public final class NetPatch {
    private NetPatch() {}

    private static final PacketTransform IDENTITY = new PacketTransform.Identity();

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void receive(NetworkManager net, Packet packet, INetHandler listener) {
        if (Engine.INSTANCE == null) {
            packet.processPacket(listener);
            return;
        }
        DirectionalPacketEvent event = EventBus.post(new DirectionalPacketEvent(packet, false));
        if (event.isCancelled()) return;
        Packet p = event.packet;
        AtomicReference<PacketTransform> ref = new AtomicReference<>(IDENTITY);
        if (net.direction == EnumPacketDirection.CLIENTBOUND) {
            InboundPacketQueue.fallbackEventLoop = net.channel.eventLoop();
            if (Engine.inboundPacketQueue != null) {
                Engine.inboundPacketQueue.offer(p, () -> apply(net, ref, p), ref, net.packetListener);
                return;
            }
        }
        apply(net, ref, p);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void apply(NetworkManager net, AtomicReference<PacketTransform> ref, Packet raw) {
        Packet packet = raw;
        if (Engine.inboundPacketQueue != null && Engine.inboundPacketQueue.transform != null) {
            packet = Engine.inboundPacketQueue.transform.transform(packet);
        }
        PacketTransform t = ref != null ? ref.get() : null;
        if (t != null) packet = t.transform(packet);
        EventBus.post(new LowLevelPacketReceiveEvent(packet));
        if (Mc.sunshine != null) Mc.sunshine.onIncomingPacket(packet);
        try {
            packet.processPacket(net.packetListener);
        } catch (ThreadQuickExitException ignored) {
        } catch (Throwable t2) {
            t2.printStackTrace();
        }
    }

    // returns the packet to send, or null when it was cancelled
    @SuppressWarnings("rawtypes")
    public static Packet send(NetworkManager net, Packet packet) {
        if (Engine.INSTANCE == null || Mc.noEvent || net.direction != EnumPacketDirection.CLIENTBOUND) return packet;
        DirectionalPacketEvent event = EventBus.post(new DirectionalPacketEvent(packet, true));
        return event.isCancelled() ? null : event.packet;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void dispatch(NetworkManager net, Packet packet, GenericFutureListener<? extends Future<? super Void>>[] listeners) {
        boolean notify = Engine.INSTANCE != null && net.direction == EnumPacketDirection.CLIENTBOUND
                && EnumConnectionState.getFromPacket(packet) == EnumConnectionState.PLAY;
        if (!notify) {
            net.dispatchPacket(packet, listeners);
            return;
        }
        AtomicReference<PacketTransform> ref = new AtomicReference<>(IDENTITY);
        Runnable action = () -> {
            if (net.channel.eventLoop().inEventLoop()) write(net, ref, packet, listeners);
            else net.channel.eventLoop().execute(() -> write(net, ref, packet, listeners));
        };
        if (Engine.outboundPacketQueue != null) {
            Engine.outboundPacketQueue.offer(packet, action, ref, null);
        } else {
            action.run();
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void write(NetworkManager net, AtomicReference<PacketTransform> ref, Packet raw, GenericFutureListener<? extends Future<? super Void>>[] listeners) {
        Packet packet = raw;
        if (Engine.outboundPacketQueue != null && Engine.outboundPacketQueue.transform != null) {
            packet = Engine.outboundPacketQueue.transform.transform(packet);
        }
        PacketTransform t = ref != null ? ref.get() : null;
        if (t != null) packet = t.transform(packet);
        if (packet == null) return;
        if (Mc.sunshine != null) Mc.sunshine.onOutgoingPacket(packet);
        EventBus.post(new LowLevelPacketSendEvent(packet));
        net.dispatchPacket(packet, listeners);
    }
}
