package me.horse.port.module.impl.player.fastuse;

import me.horse.port.module.impl.player.fastuse.feature.AutomationFeature;

public abstract class FastUseFeature implements me.horse.port.event.Listener, me.horse.port.util.MinecraftInstance {
    public final FastUseModule module;

    protected FastUseFeature(FastUseModule module) { this.module = module; }

    public void onEnable() { }

    public void onDisable() { }

    public abstract boolean isFeatureEnabled();

    public boolean isActive() {
        if (!module.isEnabled()) return false;
        if (this instanceof AutomationFeature) return true;
        return isFeatureEnabled();
    }
}
