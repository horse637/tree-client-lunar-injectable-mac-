package me.horse.port.util.anticheat.model;
import me.horse.port.Engine;
import me.horse.port.server.ServerType;
import me.horse.port.util.anticheat.blocker.BlockerState;
import me.horse.port.anticheat.impl.AntiGamingChairAntiCheat;
public final class AntiGamingChairModel extends AntiCheatModel {
    public Object field20;
    public AntiGamingChairModel(ServerType serverType) { super(serverType); }
    public void setServerData(BlockerState server) {
        super.setServerData(server);
        if (server.featureBlocker.getAntiCheat(AntiGamingChairAntiCheat.class) != null)
            throw new IllegalStateException("Anti-cheat model already registered");
        server.featureBlocker.antiCheats.put(AntiGamingChairAntiCheat.class, new AntiGamingChairAntiCheat(me.horse.port.anticheat.feature.Features.DOUBLE_JUMP_MMC));
    }
    public boolean allowsCapabilityC() { return true; }
    public boolean allowsCapabilityD() { return true; }
}
