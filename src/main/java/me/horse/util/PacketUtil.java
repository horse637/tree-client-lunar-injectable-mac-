package me.horse.util;

import me.horse.hook.PacketInterceptor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.network.Packet;

public final class PacketUtil {
    private PacketUtil() {
    }

    public static void send(Packet<?> packet) {
        NetHandlerPlayClient handler = Minecraft.getMinecraft().getNetHandler();
        if (handler != null) {
            handler.getNetworkManager().sendPacket(packet);
        }
    }

    // goes straight to the server without firing PacketEvent.Send
    public static void sendSilent(Packet<?> packet) {
        PacketInterceptor.markSilent(packet);
        send(packet);
    }
}
