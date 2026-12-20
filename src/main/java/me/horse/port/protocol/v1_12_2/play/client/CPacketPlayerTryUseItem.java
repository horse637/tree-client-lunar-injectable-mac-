package me.horse.port.protocol.v1_12_2.play.client;

import me.horse.port.protocol.type.EnumHand;
import me.horse.port.protocol.v1_12_2.ProtocolPacket;
import me.horse.port.protocol.v1_12_2.ProtocolPacketBuffer;
import me.horse.port.protocol.v1_12_2.play.PlayServerHandler;
import java.io.IOException;

public class CPacketPlayerTryUseItem implements ProtocolPacket<PlayServerHandler> {
    private EnumHand hand;

    public CPacketPlayerTryUseItem() {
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
