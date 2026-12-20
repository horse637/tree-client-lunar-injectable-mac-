package me.horse.port.module.impl.combat.killaura.target.priority;

import me.horse.port.setting.ModeOption;
import me.horse.port.util.MinecraftInstance;
import me.horse.port.util.anticheat.entity.TrackedLivingEntity;

public abstract class TargetPriority implements ModeOption, MinecraftInstance {
    protected final String name;
    protected TargetPriority(String name) { this.name = name; }
    public boolean usesSecondaryPriority() { return true; }
    @Override public String getName() { return name; }
    public abstract double score(TrackedLivingEntity target);
}
