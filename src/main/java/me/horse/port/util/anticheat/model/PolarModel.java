package me.horse.port.util.anticheat.model;
import me.horse.port.Engine;
import me.horse.port.server.ServerType;
import me.horse.port.util.anticheat.blocker.BlockerState;
import me.horse.port.anticheat.impl.PolarAntiCheat;
import me.horse.port.game.mineplex.MineplexGame;
public final class PolarModel extends AntiCheatModel {
    public Object field20;
    public PolarModel(ServerType serverType) { super(serverType); }
    public void setServerData(BlockerState server) {
        super.setServerData(server);
        if (server.featureBlocker.getAntiCheat(PolarAntiCheat.class) != null)
            throw new IllegalStateException("Anti-cheat model already registered");
        server.featureBlocker.antiCheats.put(PolarAntiCheat.class, new PolarAntiCheat(() -> Engine.mineplexGameTracker.state.game
                        == MineplexGame.LOBBY)
                );
    }
    public boolean allowsCapabilityC() { return (Engine.mineplexGameTracker.state.game.flags & 4) == 0; }
    public boolean allowsCapabilityD() { return true; }
}
