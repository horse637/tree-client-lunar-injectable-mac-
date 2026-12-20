package me.horse.port.module.impl.player.autorewound.feature;

import me.horse.port.event.Listener;
import me.horse.port.module.impl.player.autorewound.AutoRewoundModule;
import me.horse.port.server.ServerType;
import me.horse.port.util.MinecraftInstance;
import me.horse.port.util.anticheat.ServerTracker;

public abstract class AutoRewoundFeature implements Listener, MinecraftInstance {
    public final AutoRewoundModule owner;

    protected AutoRewoundFeature(AutoRewoundModule owner) {
        this.owner = owner;
    }

    protected abstract boolean isFeatureEnabled();

    public boolean isActive() {
        return owner.isEnabled()
                && ServerTracker.INSTANCE.serverState != null
                && ServerTracker.INSTANCE.serverState.antiCheatModel != null
                && ServerTracker.INSTANCE.serverState.antiCheatModel.serverType == ServerType.REWOUND
                && isFeatureEnabled();
    }
}
