package me.horse.port.module.impl.player.nofall;

import me.horse.port.event.Listener;
import me.horse.port.setting.ModeOption;
import me.horse.port.util.MinecraftInstance;

public abstract class NoFallMode implements Listener, MinecraftInstance, ModeOption {
    public final NoFallModule module;
    public final String name;
    protected NoFallMode(NoFallModule module, String name) { this.module = module; this.name = name; }
    public String getName() { return name; }
    public boolean isActive() { return module.isActive() && module.mode.getValue() == this; }
}
