package me.horse.event.impl;

import me.horse.event.Event;
import net.minecraft.entity.Entity;

public final class AttackEvent extends Event {
    private final Entity target;

    public AttackEvent(Entity target) {
        this.target = target;
    }

    public Entity getTarget() {
        return target;
    }
}
