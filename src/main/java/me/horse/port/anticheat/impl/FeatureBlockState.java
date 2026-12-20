package me.horse.port.anticheat.impl;

import me.horse.port.anticheat.AntiCheat;
import me.horse.port.anticheat.feature.Feature;
import me.horse.port.util.Timer;
import java.util.LinkedHashSet;

public final class FeatureBlockState {
    public final Timer creationTimer = new Timer();
    public final Timer lastReportTimer = new Timer();
    public final Feature feature;
    public final LinkedHashSet<AntiCheat> blockingAntiCheats = new LinkedHashSet<>();
    public Object field20;

    public FeatureBlockState(Feature feature) { this.feature = feature; }
}
