package me.horse.port.module.impl.movement.longjump;

import me.horse.port.event.Listener;
import me.horse.port.setting.ModeOption;
import me.horse.port.util.MinecraftInstance;

public abstract class LongJumpMode implements Listener, MinecraftInstance, ModeOption {
    protected final LongJumpModule module;
    protected LongJumpMode(LongJumpModule module) { this.module = module; }

    public void onDisable() { }

    public boolean isActive() { return module.isEnabled() && module.mode.getValue() == this; }
    public abstract void onEnable();
}
