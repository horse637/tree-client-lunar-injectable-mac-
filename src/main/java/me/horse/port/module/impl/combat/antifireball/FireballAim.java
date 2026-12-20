package me.horse.port.module.impl.combat.antifireball;

import me.horse.port.util.anticheat.entity.TrackedFireball;
import me.horse.port.util.rotation.AimPoint;

final class FireballAim {
    final TrackedFireball fireball;
    final AimPoint aim;

    FireballAim(TrackedFireball fireball, AimPoint aim) {
        this.fireball = fireball;
        this.aim = aim;
    }
}
