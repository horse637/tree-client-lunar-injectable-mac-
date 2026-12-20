package me.horse.port.game.packet;

import net.minecraft.network.Packet;

@FunctionalInterface
public interface PacketQueueFilter {
    boolean isPacketQueueAllowed(Packet<?> packet);
}
