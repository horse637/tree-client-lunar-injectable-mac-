package me.horse.port.anticheat.impl;

import me.horse.port.anticheat.AntiCheat;
import me.horse.port.anticheat.feature.Feature;
import java.util.Arrays;
import java.util.function.BooleanSupplier;

public class VulcanAntiCheat extends AntiCheat {
    public Object field16;
    public VulcanAntiCheat(Feature... allowed) {
        super("Vulcan");
        allowedFeatures.addAll(Arrays.asList(allowed));
    }
}
