package me.horse.port.protocol.v1_12_2.play.client;

import me.horse.port.protocol.v1_12_2.ProtocolPacket;
import me.horse.port.protocol.v1_12_2.ProtocolPacketBuffer;
import me.horse.port.protocol.v1_12_2.play.PlayServerHandler;
import java.io.IOException;
import java.util.UUID;

public class CPacketSpectate implements ProtocolPacket<PlayServerHandler> {
    private UUID id;

    public CPacketSpectate() {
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
