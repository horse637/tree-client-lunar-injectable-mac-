package me.horse.port.module.impl.combat.backtrack;

import me.horse.port.game.packet.PacketHold;
import me.horse.port.util.Timer;
import net.minecraft.util.AxisAlignedBB;

final class DelayedPacket {
    final PacketHold hold;
    final Timer timer;
    final AxisAlignedBB box;
    DelayedPacket(PacketHold hold, AxisAlignedBB box) {
        this.hold = hold;
        this.box = box;
        this.timer = new Timer();
    }
}
