package me.horse.port.anticheat.feature;

import me.horse.port.anticheat.AntiCheat;
import me.horse.port.util.anticheat.ServerTracker;
import me.horse.port.util.anticheat.blocker.FeatureBlocker;
import me.horse.port.module.impl.player.AntiCheatModule;

public class Feature {
    public String name;
    public boolean unrestricted;
    public Object field12;

    public Feature(String name, boolean unrestricted) {
        this.name = name;
        this.unrestricted = unrestricted;
    }

    public boolean isAllowed() {
        if (!AntiCheatModule.restrictionsEnabled) return true;
        var server = ServerTracker.INSTANCE.serverState;
        if (server == null || server.featureBlocker == null) return true;
        FeatureBlocker blocker = server.featureBlocker;
        for (AntiCheat antiCheat : blocker.antiCheats.values()) {
            if (!antiCheat.isAllowed(this)) {
                blocker.reportBlocked(antiCheat, this);
                return false;
            }
        }
        return true;
    }
}
