package me.horse.port.anticheat.impl;

import me.horse.port.anticheat.AntiCheat;
import me.horse.port.anticheat.feature.Feature;
import java.util.Arrays;
import java.util.function.BooleanSupplier;

public class WatchdogAntiCheat extends AntiCheat {
    public Object field16;
    public WatchdogAntiCheat(BooleanSupplier condition, Feature... allowed) {
        super("Watchdog", condition);
        allowedFeatures.addAll(Arrays.asList(allowed));
    }
}
