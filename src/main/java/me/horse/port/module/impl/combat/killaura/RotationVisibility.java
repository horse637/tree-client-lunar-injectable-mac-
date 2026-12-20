package me.horse.port.module.impl.combat.killaura;

import me.horse.port.setting.ModeOption;

public enum RotationVisibility implements ModeOption {
    SILENT("Silent"), LOCK_ON("Lock on"), LINEAR("Linear");
    private final String displayName;
    RotationVisibility(String displayName) { this.displayName = displayName; }
    @Override public String getName() { return displayName; }
}
