package me.horse.port.module.impl.movement;

import me.horse.port.setting.ModeOption;

public enum TerrainMode implements ModeOption {
    LEGIT("Legit", null),
    VANILLA("Vanilla", me.horse.port.anticheat.feature.Features.TERRAIN_VANILLA),
    VULCAN("Vulcan", me.horse.port.anticheat.feature.Features.TERRAIN_VULCAN),
    HYPIXEL("Hypixel", null);

    private final String displayName;
    public final me.horse.port.anticheat.feature.ModuleFeature field20;

    TerrainMode(String displayName, me.horse.port.anticheat.feature.ModuleFeature field20) {
        this.displayName = displayName;
        this.field20 = field20;
    }

    @Override public String getName() { return displayName; }

}
