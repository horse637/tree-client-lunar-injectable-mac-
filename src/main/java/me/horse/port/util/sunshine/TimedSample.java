package me.horse.port.util.sunshine;
import net.minecraft.network.Packet;
import me.horse.port.util.Timer;
public class TimedSample {
    public final Packet<?> value;
    public final Timer timer = new Timer();
    public Object field12;
    public TimedSample(Packet<?> value) { this.value = value; }
}
