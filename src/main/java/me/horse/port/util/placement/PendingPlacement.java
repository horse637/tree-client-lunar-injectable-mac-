package me.horse.port.util.placement;
import net.minecraft.client.Minecraft;
public class PendingPlacement {
    public Object source;
    public String reason;
    public String detail;
    public double weight;
    public Object field24;
    public PendingPlacement(Object source, String reason, String detail, double weight) {
        this.source = source; this.reason = reason; this.detail = detail; this.weight = weight;
    }
    public void report() {
        var player = Minecraft.getMinecraft().thePlayer;
        if (player == null) return;
        var connection = player.sendQueue;
        if (connection == null || connection.getNetworkManager() == null
                || me.horse.port.mc.Mc.sunshine == null) return;
        me.horse.port.util.sunshine.SunshineAnticheat anticheat =
                (me.horse.port.util.sunshine.SunshineAnticheat) me.horse.port.mc.Mc.sunshine;
        if (anticheat.intave == null) return;
        anticheat.intave.recordViolation(new PlacementRecord(source, reason, detail, weight));
    }
}
