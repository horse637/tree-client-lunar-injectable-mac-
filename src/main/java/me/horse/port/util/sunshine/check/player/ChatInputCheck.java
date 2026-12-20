package me.horse.port.util.sunshine.check.player;
import me.horse.port.util.sunshine.check.SunshineCheck;
import me.horse.port.util.sunshine.listener.OutgoingPacketListener;
import net.minecraft.network.Packet;
public class ChatInputCheck extends SunshineCheck implements OutgoingPacketListener {
    public ChatInputCheck() { super("Chat Input", "Sent a chat message while doing another action."); }
    @Override public void onOutgoingPacket(Packet<?> packet) { }
}
