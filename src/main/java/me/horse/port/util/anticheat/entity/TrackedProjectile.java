package me.horse.port.util.anticheat.entity;

import me.horse.port.event.ProjectileShooterEvent;
import me.horse.port.server.ServerType;
import me.horse.port.util.anticheat.ServerTracker;
import net.minecraft.entity.Entity;

public abstract class TrackedProjectile<T extends Entity> extends TrackedEntity<T> implements Projectile {
    public Entity shooter;
    protected TrackedProjectile(T entity) { super(entity); }
    public Entity getShooter() { return shooter; }
    public void setShooter(Entity shooter) {
        this.shooter = shooter;
    }
}
