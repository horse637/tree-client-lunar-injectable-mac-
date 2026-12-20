package me.horse.port.module.impl.combat.killaura.target;

import me.horse.port.util.Timer;
import me.horse.port.util.anticheat.entity.TrackedLivingEntity;
import me.horse.port.util.rotation.AimPoint;

public class TargetInfo {
    public final TrackedLivingEntity entity;
    public AimPoint aimPoint;
    public Timer extraAttackTimer;
    public final Timer attackTimer = new Timer(0L);
    public TargetInfo(TrackedLivingEntity entity) { this.entity = entity; }
}
