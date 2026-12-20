package me.horse.event.impl;

import me.horse.event.Event;
import net.minecraft.network.Packet;

// fires on the netty thread, use mc.addScheduledTask for anything that touches the world
public abstract class PacketEvent extends Event {
    private Packet<?> packet;

    protected PacketEvent(Packet<?> packet) {
        this.packet = packet;
    }

    public Packet<?> getPacket() {
        return packet;
    }

    public void setPacket(Packet<?> packet) {
        this.packet = packet;
    }

    public static final class Send extends PacketEvent {
        public Send(Packet<?> packet) {
            super(packet);
        }
    }

    public static final class Receive extends PacketEvent {
        public Receive(Packet<?> packet) {
            super(packet);
        }
    }
}
