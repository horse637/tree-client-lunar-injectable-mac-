package me.horse.port.hypixel.game.zombies.entity;

import me.horse.port.util.MinecraftInstance;
import net.minecraft.entity.Entity;

public abstract class TrackedEntityRef implements MinecraftInstance {
    public me.horse.port.hypixel.game.zombies.ZombiesGameState state;
    public final int entityId;

    protected TrackedEntityRef(int entityId) { this.entityId = entityId; }
    public abstract void update();
    public abstract boolean isExpired();

    public Entity getEntity() {
        return mc.theWorld == null ? null : mc.theWorld.getEntityByID(entityId);
    }
}
