package me.horse.port.module.impl.combat;
import me.horse.port.setting.ModeOption;
public enum MoreKnockbackMode implements ModeOption {
    W_TAP("W Tap"), SNEAK("Sneak"), NO_STOP("No Stop"), SILENT("Silent");
    private final String displayName;
    MoreKnockbackMode(String displayName) { this.displayName = displayName; }
    @Override public String getName() { return displayName; }
}
