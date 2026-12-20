package me.horse.port.util.sunshine.check.interact;
import me.horse.port.util.sunshine.*;
import me.horse.port.util.sunshine.check.SunshineCheck;
import me.horse.port.util.sunshine.listener.OutgoingPacketListener;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C03PacketPlayer;
import me.horse.port.util.sunshine.CheckCategory;
public final class RotationCheck extends SunshineCheck implements OutgoingPacketListener {
    public RotationCheck() { super("Rotation", "No description provided"); }
    @Override public void onOutgoingPacket(Packet<?> packet) {
        if (packet instanceof C03PacketPlayer) {
            C03PacketPlayer p=(C03PacketPlayer)packet;
            if (p.getRotating() && !p.tree$forkField39 && Math.abs(p.getPitch())>90.0F)
                fail(new ViolationDetails(CheckCategory.KICK,"Impossible pitch").put("pitch",p.getPitch()));
        }
    }
}
