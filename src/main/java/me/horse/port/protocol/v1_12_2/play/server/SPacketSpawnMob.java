package me.horse.port.protocol.v1_12_2.play.server;

import me.horse.port.protocol.v1_12_2.ProtocolPacket;
import me.horse.port.protocol.v1_12_2.ProtocolPacketBuffer;
import me.horse.port.protocol.v1_12_2.datasync.EntityDataManager;
import me.horse.port.protocol.v1_12_2.datasync.EntityDataManagerEntry;
import me.horse.port.protocol.v1_12_2.play.PlayClientHandler;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

public class SPacketSpawnMob implements ProtocolPacket<PlayClientHandler> {
    private int entityId;
    private UUID uniqueId;
    private int type;
    private double x;
    private double y;
    private double z;
    private int velocityX;
    private int velocityY;
    private int velocityZ;
    private byte yaw;
    private byte pitch;
    private byte headPitch;
    private EntityDataManager dataManager;
    private List<EntityDataManagerEntry<?>> dataEntries;

    public SPacketSpawnMob() {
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
