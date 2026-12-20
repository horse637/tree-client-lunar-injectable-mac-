package me.horse.port.util.anticheat.model.check;
import me.horse.port.util.anticheat.model.AntiCheatCheck;
import me.horse.port.util.anticheat.blocker.BlockerState;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S01PacketJoinGame;
public class TransactionDelayCheck extends AntiCheatCheck {
    public boolean field6;
    public BlockerState server;
    public Object field12;
    public void setServerData(BlockerState server) { this.server = server; }
    public boolean onPacket(Packet<?> packet) {
        if (!(packet instanceof S01PacketJoinGame) || field6) return false;
        field6 = true;
        if (server == null) {
            return false;
        }
        if (server.field40 < 9L) {
            return false;
        }
        return true;
    }

}
