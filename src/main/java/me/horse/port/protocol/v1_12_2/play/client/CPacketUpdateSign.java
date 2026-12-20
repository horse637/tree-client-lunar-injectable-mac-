package me.horse.port.protocol.v1_12_2.play.client;

import me.horse.port.protocol.v1_12_2.ProtocolPacket;
import me.horse.port.protocol.v1_12_2.ProtocolPacketBuffer;
import me.horse.port.protocol.v1_12_2.play.PlayServerHandler;
import java.io.IOException;
import java.lang.String;
import net.minecraft.util.BlockPos;

public class CPacketUpdateSign implements ProtocolPacket<PlayServerHandler> {
    private BlockPos position;
    private String[] lines;

    public CPacketUpdateSign() {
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
