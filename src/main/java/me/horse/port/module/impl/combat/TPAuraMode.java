package me.horse.port.module.impl.combat;
import me.horse.port.setting.ModeOption;
public enum TPAuraMode implements ModeOption {
    HOUSING("Housing");
    private final String displayName;
    TPAuraMode(String displayName) { this.displayName = displayName; }
    @Override public String getName() { return displayName; }
}
