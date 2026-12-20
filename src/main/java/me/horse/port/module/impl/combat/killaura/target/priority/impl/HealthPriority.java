package me.horse.port.module.impl.combat.killaura.target.priority.impl;

import me.horse.port.module.impl.combat.killaura.target.priority.TargetPriority;
import me.horse.port.util.DamageUtil;
import me.horse.port.util.anticheat.entity.TrackedLivingEntity;
import net.minecraft.entity.EntityLivingBase;

public class HealthPriority extends TargetPriority {
    public HealthPriority() { super("Health"); }
    @Override public double score(TrackedLivingEntity target) {
        return target.getTotalHealth() * 100.0D;
    }
}
