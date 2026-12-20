package me.horse.port.protocol.v1_12_2.play.server;

import me.horse.port.protocol.v1_12_2.ProtocolPacket;
import me.horse.port.protocol.v1_12_2.ProtocolPacketBuffer;
import me.horse.port.protocol.v1_12_2.play.PlayClientHandler;
import java.io.IOException;
import java.util.EnumSet;

public class SPacketPlayerPosLook implements ProtocolPacket<PlayClientHandler> {
    private double x;
    private double y;
    private double z;
    private float yaw;
    private float pitch;
    private EnumSet<SPacketPlayerPosLookFlag> flags;
    private int teleportId;

    public SPacketPlayerPosLook() {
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
