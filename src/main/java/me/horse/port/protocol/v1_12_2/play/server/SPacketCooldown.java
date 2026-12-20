package me.horse.port.protocol.v1_12_2.play.server;

import me.horse.port.protocol.v1_12_2.ProtocolPacket;
import me.horse.port.protocol.v1_12_2.ProtocolPacketBuffer;
import me.horse.port.protocol.v1_12_2.play.PlayClientHandler;
import java.io.IOException;
import net.minecraft.item.Item;

public class SPacketCooldown implements ProtocolPacket<PlayClientHandler> {
    private Item item;
    private int ticks;

    public SPacketCooldown() {
    }

    @Override
    public void readPacketData(ProtocolPacketBuffer buffer) throws IOException {
    }

    @Override
    public void writePacketData(ProtocolPacketBuffer buffer) throws IOException {
    }

    @Override
    public void processPacket(PlayClientHandler handler) {
    }
}
