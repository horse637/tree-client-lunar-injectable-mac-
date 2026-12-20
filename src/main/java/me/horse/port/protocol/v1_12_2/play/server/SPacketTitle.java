package me.horse.port.protocol.v1_12_2.play.server;

import me.horse.port.protocol.v1_12_2.ProtocolPacket;
import me.horse.port.protocol.v1_12_2.ProtocolPacketBuffer;
import me.horse.port.protocol.v1_12_2.play.PlayClientHandler;
import java.io.IOException;
import net.minecraft.util.IChatComponent;

public class SPacketTitle implements ProtocolPacket<PlayClientHandler> {
    private SPacketTitleType type;
    private IChatComponent message;
    private int fadeInTime;
    private int displayTime;
    private int fadeOutTime;

    public SPacketTitle() {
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
