package me.horse.port.module.impl.combat.targetstrafe;
import me.horse.port.util.anticheat.entity.TrackedLivingEntity;
public final class StrafeState {
    public final TrackedLivingEntity target;
    public StrafeDirection direction;
    public float movementYaw;
    public StrafeState(TrackedLivingEntity target) { this.target = target; direction = StrafeDirection.LEFT; }
}
