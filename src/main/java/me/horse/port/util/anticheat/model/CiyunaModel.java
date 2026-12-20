package me.horse.port.util.anticheat.model;

import me.horse.port.Engine;
import me.horse.port.server.ServerType;

public final class CiyunaModel extends AntiCheatModel {
    public CiyunaModel(ServerType serverType) {
        super(serverType);
    }

    @Override
    public boolean allowsCapabilityC() {
        var state = Engine.rewoundGameTracker.state;
        return state.startTimer != null && !state.ended && !state.allowFlying && (state.game.flags & 0x20) == 0;
    }

    @Override
    public boolean allowsCapabilityD() {
        return true;
    }
}
