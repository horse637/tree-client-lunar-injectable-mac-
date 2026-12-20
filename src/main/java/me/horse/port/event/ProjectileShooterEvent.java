package me.horse.port.event;

public final class ProjectileShooterEvent extends Event {
    public me.horse.port.util.anticheat.entity.TrackedProjectile projectile;
    public net.minecraft.entity.Entity shooter;

    public ProjectileShooterEvent(me.horse.port.util.anticheat.entity.TrackedProjectile projectile, net.minecraft.entity.Entity shooter) {
        this.projectile = projectile;
        this.shooter = shooter;
    }
}
