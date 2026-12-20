package me.horse.port.util.anticheat.model.check;
import me.horse.port.util.anticheat.model.AntiCheatCheck;
import me.horse.port.util.anticheat.blocker.BlockerState;
import me.horse.port.ui.hud.notification.NotificationBuilder;
import net.minecraft.network.Packet;
import java.net.InetAddress;
import java.net.Inet6Address;
import java.nio.charset.StandardCharsets;
public class InternalErrorCheck extends AntiCheatCheck {
    public Object field8;
    public void setServerData(BlockerState server) {
        byte[] reason = validateAddress(server);
        if (reason == null) return;
        NotificationBuilder notification = new NotificationBuilder();
        notification.title = "Internal Error";
        notification.addText("An internal error occurred.", (int) 4290690237L);
        notification.show();
    }

    public boolean onPacket(Packet<?> packet) { return false; }
    public byte[] validateAddress(BlockerState server) {
        if (server.field48 != 25565) return ("-X:Pt" + server.field48).getBytes(StandardCharsets.UTF_8);
        InetAddress address = (InetAddress) server.field16;
        if (address == null) return new byte[] {45, 88, 58, 78, 111, 110, 101};
        if (address.isLoopbackAddress()) return "-X:Lpb".getBytes(StandardCharsets.UTF_8);
        if (address.isLinkLocalAddress()) return new byte[] {45, 88, 58, 76, 108, 98};
        if (address.isAnyLocalAddress()) return new byte[] {45, 88, 58, 65, 108, 97};
        if (address instanceof Inet6Address) return "-X:Is6".getBytes(StandardCharsets.UTF_8);
        passed = true;
        return null;
    }
}
