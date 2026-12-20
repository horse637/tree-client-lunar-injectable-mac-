package me.horse.port.util.sunshine.tracker;
import me.horse.port.util.sunshine.SunshineAnticheat;
import me.horse.port.util.sunshine.listener.OutgoingPacketListener;
import net.minecraft.network.Packet;
public class NoopPacketTracker implements OutgoingPacketListener {
    public final SunshineAnticheat anticheat;
    public Object field8;
    public NoopPacketTracker(SunshineAnticheat anticheat) { this.anticheat = anticheat; }
    @Override public void onOutgoingPacket(Packet<?> packet) { }
}
