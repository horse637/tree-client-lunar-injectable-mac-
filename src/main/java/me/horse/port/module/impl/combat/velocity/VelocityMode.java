package me.horse.port.module.impl.combat.velocity;

import me.horse.port.event.Listener;
import me.horse.port.setting.ModeOption;
import me.horse.port.util.MinecraftInstance;

public abstract class VelocityMode implements Listener, MinecraftInstance, ModeOption {
    protected final VelocityModule module;
    protected final String name;

    protected VelocityMode(VelocityModule module, String name) { this.module = module; this.name = name; }
    public void reset() { }
    @Override public String getName() { return name; }
    public String getSuffix() { return name; }
    public boolean isActive() { return module.isEnabled() && module.mode.getValue() == this; }
}
