package me.horse.port.module.impl.combat.builder.feature;

import me.horse.port.event.Listener;
import me.horse.port.module.impl.combat.builder.BuilderModule;
import me.horse.port.module.impl.movement.scaffold.ScaffoldModule;
import me.horse.port.util.GameStateUtil;
import me.horse.port.util.MinecraftInstance;

public abstract class BuilderComponent implements Listener, MinecraftInstance {
    public final BuilderModule owner;

    protected BuilderComponent(BuilderModule owner) { this.owner = owner; }

    public boolean isEnabled() {
        if (!owner.isEnabled() || !((BuilderFeature) this).active) return false;
        if (ScaffoldModule.INSTANCE.isEnabled()
                && ScaffoldModule.INSTANCE.placeReady) return false;
        return GameStateUtil.isActive();
    }
}
