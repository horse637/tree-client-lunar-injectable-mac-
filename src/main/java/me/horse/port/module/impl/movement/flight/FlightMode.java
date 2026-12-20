package me.horse.port.module.impl.movement.flight;

import me.horse.port.event.Listener;
import me.horse.port.setting.ModeOption;
import me.horse.port.util.MinecraftInstance;

public abstract class FlightMode implements Listener, MinecraftInstance, ModeOption {
    protected final FlightModule module;
    protected final String name;

    protected FlightMode(FlightModule module, String name) {
        this.module = module;
        this.name = name;
    }

    @Override
    public String getName() {
        return name;
    }

    public void onEnable() {
    }

    public void onDisable() {
    }

    public boolean isActive() {
        return module.isEnabled() && module.mode.getValue() == this;
    }
}
