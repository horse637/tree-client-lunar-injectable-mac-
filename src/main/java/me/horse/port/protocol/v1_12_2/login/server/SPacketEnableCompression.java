package me.horse.port.protocol.v1_12_2.login.server;

import me.horse.port.protocol.v1_12_2.ProtocolPacket;
import me.horse.port.protocol.v1_12_2.ProtocolPacketBuffer;
import me.horse.port.protocol.v1_12_2.login.LoginClientHandler;
import java.io.IOException;

public class SPacketEnableCompression implements ProtocolPacket<LoginClientHandler> {
    private int compressionThreshold;

    public SPacketEnableCompression() {
    }

    @Override
    public void readPacketData(ProtocolPacketBuffer buffer) throws IOException {
    }

    @Override
    public void writePacketData(ProtocolPacketBuffer buffer) throws IOException {
    }

    @Override
    public void processPacket(LoginClientHandler handler) {
    }
}
