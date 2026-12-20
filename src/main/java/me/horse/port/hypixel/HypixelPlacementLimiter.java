package me.horse.port.hypixel;

import me.horse.port.event.Listener;
import me.horse.port.util.MinecraftInstance;
import me.horse.port.util.RandomUtil;
import me.horse.port.util.Timer;

public final class HypixelPlacementLimiter implements Listener, MinecraftInstance {
    public int placements;
    public Timer timer;
    public static final double TIMING_MARGIN;

    static {
        TIMING_MARGIN = 0.001 - RandomUtil.nextDouble(0.00001, 0.00005);
    }
}
