package me.horse.port.module.impl.combat.killaura;

import me.horse.port.setting.ModeOption;

public enum LookForMode implements ModeOption {
    ONE_TICK("One Tick"), INSTANT("Zero Ticks"), DISABLED("Disabled");
    private final String displayName;
    LookForMode(String displayName) { this.displayName = displayName; }
    @Override public String getName() { return displayName; }
}
