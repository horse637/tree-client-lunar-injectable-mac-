package me.horse.port.module.impl.movement.sprint;

import me.horse.port.event.Listener;
import me.horse.port.setting.ModeOption;
import me.horse.port.util.MinecraftInstance;

public abstract class OmniSprintMode implements Listener, MinecraftInstance, ModeOption {
    protected final SprintModule module;
    private final String name;

    protected OmniSprintMode(SprintModule module, String name) { this.module = module; this.name = name; }

    @Override public String getName() { return name; }

    public boolean isActive() {
        return module.isEnabled() && module.omnidirectionalEnabled.isEnabled() && module.omnidirectionalMode.getValue() == this;
    }

    public void onEnable() { }
    public void onDisable() { }
}
