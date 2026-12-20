package me.horse.port.module.impl.movement.sprint;

import me.horse.port.setting.ModeOption;

public enum OmniSprintConditionMode implements ModeOption {
    ALWAYS("Always"),
    AIR_ONLY("Only in air"),
    GROUND_ONLY("Only on ground"),
    NO_JUMP("Not when jumping");

    private final String displayName;

    OmniSprintConditionMode(String displayName) { this.displayName = displayName; }

    @Override public String getName() { return displayName; }

}
