package me.horse.port.util.anticheat.model;

import me.horse.port.util.anticheat.blocker.BlockerState;
import net.minecraft.network.Packet;

public abstract class AntiCheatCheck {
    public byte id;
    public boolean passed;
    public void setServerData(BlockerState server) { }
    public abstract boolean onPacket(Packet<?> packet);
}
