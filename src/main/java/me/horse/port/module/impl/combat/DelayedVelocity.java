package me.horse.port.module.impl.combat;

import me.horse.port.game.packet.PacketHold;
import me.horse.port.util.Cooldown;
import net.minecraft.util.Vec3;

record DelayedVelocity(PacketHold blockRule, Cooldown stopwatch, Vec3 motion, boolean forced) {
    @Override public String toString() {
        return "k[blockRule=" + blockRule + ", stopwatch=" + stopwatch + ", motion=" + motion + ", forced=" + forced + "]";
    }
}
