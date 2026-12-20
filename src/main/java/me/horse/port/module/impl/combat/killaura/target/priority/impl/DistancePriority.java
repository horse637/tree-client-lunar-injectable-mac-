package me.horse.port.module.impl.combat.killaura.target.priority.impl;

import me.horse.port.module.impl.combat.killaura.target.priority.TargetPriority;
import me.horse.port.util.DamageUtil;
import me.horse.port.util.anticheat.entity.TrackedLivingEntity;
import net.minecraft.entity.EntityLivingBase;

public class DistancePriority extends TargetPriority {
    public DistancePriority() { super("Distance"); }
    @Override public double score(TrackedLivingEntity target) {
        return target.getEntity().getDistanceSqToEntity(mc.thePlayer);
    }
}
