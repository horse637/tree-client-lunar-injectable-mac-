package me.horse.core.event.events;

import me.horse.core.event.EventCancellable;
import net.minecraft.network.Packet;

public class ReceivePacketEvent extends EventCancellable {
    private final Packet<?> packet;

    public ReceivePacketEvent(Packet<?> packet) {
        this.packet = packet;
    }

    public Packet<?> getPacket() {
        return this.packet;
    }
}
