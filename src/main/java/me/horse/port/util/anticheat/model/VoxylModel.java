package me.horse.port.util.anticheat.model;
import me.horse.port.server.ServerType;
public final class VoxylModel extends AntiCheatModel {
    public Object field20;
    public VoxylModel(ServerType serverType) { super(serverType); }
    public boolean allowsCapabilityC() { return true; }
    public boolean allowsCapabilityD() { return true; }
}
