package me.horse.port.module.impl.movement.noslowdown;

import me.horse.port.anticheat.feature.Feature;
import me.horse.port.event.Listener;
import me.horse.port.setting.ModeOption;
import me.horse.port.util.MinecraftInstance;

public abstract class NoSlowMode implements Listener, MinecraftInstance, ModeOption {
    protected final NoSlowdownModule module;
    protected final String name;
    public final Feature feature;

    protected NoSlowMode(NoSlowdownModule module, String name, Feature feature) {
        this.module = module;
        this.name = name;
        this.feature = feature;
    }

    public void onDisable() {
    }

    @Override
    public String getName() {
        return name;
    }

    public void onEnable() {
    }

    public boolean isActive() {
        return module.isEnabled() && module.mode.getValue() == this && feature.isAllowed();
    }

    public abstract boolean removesSlowdown();
    public abstract boolean isBlocking();
}
