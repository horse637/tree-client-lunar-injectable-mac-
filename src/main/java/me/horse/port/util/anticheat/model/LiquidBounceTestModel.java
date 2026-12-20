package me.horse.port.util.anticheat.model;
import me.horse.port.server.ServerType;
public final class LiquidBounceTestModel extends AntiCheatModel {
    public Object field20;
    public LiquidBounceTestModel(ServerType serverType) { super(serverType); }
    public boolean allowsCapabilityC() { return true; }
    public boolean allowsCapabilityD() { return true; }
}
