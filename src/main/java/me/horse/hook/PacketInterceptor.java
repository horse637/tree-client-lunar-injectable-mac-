package me.horse.hook;

import me.horse.Tree;
import me.horse.event.impl.PacketEvent;
import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.ChannelPromise;
import net.minecraft.network.Packet;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

public final class PacketInterceptor extends ChannelDuplexHandler {
    public static final String NAME = "tree_packet_handler";

    // packets queued through PacketUtil.sendSilent skip the Send event
    private static final Set<Packet<?>> SILENT = Collections.synchronizedSet(Collections.newSetFromMap(new IdentityHashMap<>()));

    public static void inject(ChannelPipeline pipeline) {
        if (pipeline.get(NAME) == null && pipeline.get("packet_handler") != null) {
            pipeline.addBefore("packet_handler", NAME, new PacketInterceptor());
            Hooks.live("PacketInterceptor");
        } else if (pipeline.get(NAME) == null) {
            Hooks.live("PacketInterceptor missing packet_handler: " + pipeline.names());
        }
    }

    public static void markSilent(Packet<?> packet) {
        SILENT.add(packet);
    }

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        if (msg instanceof Packet && Tree.ready()) {
            Hooks.live("PacketRead");
            PacketEvent.Receive event = Tree.get().getEventBus().post(new PacketEvent.Receive((Packet<?>) msg));
            if (event.isCancelled()) {
                return;
            }
            msg = event.getPacket();
        }
        super.channelRead(ctx, msg);
    }

    @Override
    public void write(ChannelHandlerContext ctx, Object msg, ChannelPromise promise) throws Exception {
        if (msg instanceof Packet && !SILENT.remove(msg) && Tree.ready()) {
            Hooks.live("PacketWrite");
            PacketEvent.Send event = Tree.get().getEventBus().post(new PacketEvent.Send((Packet<?>) msg));
            if (event.isCancelled()) {
                promise.trySuccess();
                return;
            }
            msg = event.getPacket();
        }
        super.write(ctx, msg, promise);
    }
}
