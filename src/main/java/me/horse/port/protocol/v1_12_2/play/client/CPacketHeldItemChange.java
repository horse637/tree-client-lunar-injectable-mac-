package me.horse.port.protocol.v1_12_2.play.client;

import me.horse.port.protocol.v1_12_2.ProtocolPacket;
import me.horse.port.protocol.v1_12_2.ProtocolPacketBuffer;
import me.horse.port.protocol.v1_12_2.play.PlayServerHandler;
import java.io.IOException;

public class CPacketHeldItemChange implements ProtocolPacket<PlayServerHandler> {
    private int slotId;

    public CPacketHeldItemChange() {
    }

    @Override
    public void readPacketData(ProtocolPacketBuffer buffer) throws IOException {
    }

    @Override
    public void writePacketData(ProtocolPacketBuffer buffer) throws IOException {
    }

    @Override
    public void processPacket(PlayServerHandler handler) {
    }
}
