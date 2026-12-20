package me.horse.port.module.impl.movement.step;

import me.horse.port.anticheat.feature.Feature;
import me.horse.port.event.Listener;
import me.horse.port.setting.ModeOption;
import me.horse.port.util.MinecraftInstance;

public abstract class StepMode implements Listener, MinecraftInstance, ModeOption {
    protected final StepModule module;
    protected final String name;
    protected final Feature feature;

    protected StepMode(StepModule module, String name) {
        this.module = module;
        this.name = name;
        this.feature = "Vanilla".equals(name) ? me.horse.port.anticheat.feature.Features.STEP_VANILLA
                : "NCP".equals(name) ? me.horse.port.anticheat.feature.Features.STEP_NCP
                : me.horse.port.anticheat.feature.Features.STEP_MOTION;
    }

    @Override public String getName() { return name; }

    public boolean isActive() {
        return module.isEnabled() && module.mode.getValue() == this && feature.isAllowed();
    }
}
