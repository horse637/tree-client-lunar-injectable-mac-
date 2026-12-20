package me.horse.port.module.impl.movement.longjump;

import me.horse.port.game.packet.PacketHold;
import net.minecraft.entity.projectile.EntityFireball;

final class FireballThrow {
    final PacketHold hold;
    final double motionY;
    final EntityFireball fireball;
    FireballThrow(PacketHold hold, double motionY, EntityFireball fireball) {
        this.hold = hold;
        this.motionY = motionY;
        this.fireball = fireball;
    }
}
