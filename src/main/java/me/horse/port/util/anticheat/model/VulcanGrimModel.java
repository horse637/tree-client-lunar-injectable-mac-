package me.horse.port.util.anticheat.model;
import me.horse.port.server.ServerType;
import me.horse.port.util.anticheat.blocker.BlockerState;
import me.horse.port.anticheat.impl.GrimAntiCheat;
import me.horse.port.anticheat.impl.VulcanAntiCheat;
public final class VulcanGrimModel extends AntiCheatModel {
    public Object field20;
    public VulcanGrimModel(ServerType serverType) { super(serverType); }
    public void setServerData(BlockerState server) {
        super.setServerData(server);
        if (server.featureBlocker.getAntiCheat(GrimAntiCheat.class) != null)
            throw new IllegalStateException("Anti-cheat model already registered");
        server.featureBlocker.antiCheats.put(GrimAntiCheat.class, new GrimAntiCheat());
        if (server.featureBlocker.getAntiCheat(VulcanAntiCheat.class) != null)
            throw new IllegalStateException("Anti-cheat model already registered");
        server.featureBlocker.antiCheats.put(VulcanAntiCheat.class, new VulcanAntiCheat(
                me.horse.port.anticheat.feature.Features.VELOCITY_HORIZONTAL,
                me.horse.port.anticheat.feature.Features.TERRAIN_VULCAN,
                me.horse.port.anticheat.feature.Features.NO_SLOW_SWAP,
                me.horse.port.anticheat.feature.Features.ANTI_VOID_BLINK,
                me.horse.port.anticheat.feature.Features.STEP_MOTION,
                me.horse.port.anticheat.feature.Features.NO_MOVEMENT_FIX));
    }
    public boolean allowsCapabilityC() { return true; }
    public boolean allowsCapabilityD() { return false; }
}
