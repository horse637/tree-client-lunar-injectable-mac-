package me.horse.port.module.impl.combat.displacement;

import me.horse.port.setting.ModeOption;

public enum DisplacementPreference implements ModeOption {
    LEFT("Left"), RIGHT("Right"), TOWARDS("Towards"), RANDOM("Random");
    private final String displayName;
    DisplacementPreference(String displayName) { this.displayName = displayName; }
    @Override public String getName() { return displayName; }
}
