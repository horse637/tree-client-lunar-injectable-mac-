package me.horse.port.module.impl.player;

import me.horse.port.Engine;
import me.horse.port.game.packet.HeldPacketQueue;
import me.horse.port.setting.ModeOption;

public enum BlinkDirection implements ModeOption {
    OUTBOUND("Outbound", Engine.outboundPacketQueue),
    INBOUND("Inbound", Engine.inboundPacketQueue),
    BOTH("Both", Engine.inboundPacketQueue, Engine.outboundPacketQueue);

    private final String displayName;
    public final HeldPacketQueue<?>[] queues;
    BlinkDirection(String displayName, HeldPacketQueue<?>... queues) {
        this.displayName = displayName;
        this.queues = queues;
    }
    @Override public String getName() { return displayName; }
}
