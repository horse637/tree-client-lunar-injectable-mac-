package me.horse.port.module.impl.combat.killaura;

import me.horse.port.setting.ModeOption;

public enum KillAuraMode implements ModeOption {
    SINGLE("Single"), SWITCH("Switch");
    private final String displayName;
    KillAuraMode(String displayName) { this.displayName = displayName; }
    @Override public String getName() { return displayName; }
}
