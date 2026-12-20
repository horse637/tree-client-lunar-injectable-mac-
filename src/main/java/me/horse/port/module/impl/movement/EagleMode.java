package me.horse.port.module.impl.movement;

import me.horse.port.setting.ModeOption;

public enum EagleMode implements ModeOption {
    STATIC("Static"),
    AUTOMATIC("Automatic");

    private final String displayName;

    EagleMode(String displayName) { this.displayName = displayName; }

    @Override public String getName() { return displayName; }

}
