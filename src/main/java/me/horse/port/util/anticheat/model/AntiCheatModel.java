package me.horse.port.util.anticheat.model;

import me.horse.port.event.ProtocolWarningType;
import me.horse.port.server.ServerType;
import me.horse.port.util.anticheat.blocker.BlockerState;
import net.minecraft.network.Packet;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public abstract class AntiCheatModel {
    public ServerType serverType;
    public String field8;
    public AntiCheatCheck[] checks;
    public Set<ProtocolWarningType> field16 = new HashSet<>();
    
    protected AntiCheatModel(ServerType serverType, AntiCheatCheck... checks) {
        this.serverType = serverType;
        this.checks = checks;
    }

    public void onActivate(me.horse.port.event.DisconnectTeardownEvent event) { }

    public void setServerData(BlockerState server) {
        for (AntiCheatCheck check : checks) check.setServerData(server);
    }

    public boolean isAllChecksPassed() {
        return Arrays.stream(checks).allMatch(check -> check.passed);
    }

    public void onPacket(Packet<?> packet) {
        for (AntiCheatCheck check : checks) {
            if (!check.passed && check.onPacket(packet)) check.passed = true;
        }
    }

    public abstract boolean allowsCapabilityC();
    public abstract boolean allowsCapabilityD();
}
