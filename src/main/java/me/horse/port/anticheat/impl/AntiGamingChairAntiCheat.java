package me.horse.port.anticheat.impl;

import me.horse.port.anticheat.AntiCheat;
import me.horse.port.anticheat.feature.Feature;
import java.util.Arrays;
import java.util.function.BooleanSupplier;

public class AntiGamingChairAntiCheat extends AntiCheat {
    public Object field16;
    public AntiGamingChairAntiCheat(Feature... allowed) {
        super("AntiGamingChair");
        allowedFeatures.addAll(Arrays.asList(allowed));
    }
}
