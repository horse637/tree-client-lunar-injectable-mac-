package me.horse.port.module.impl.player.autorewound;

import me.horse.port.setting.ModeOption;

public enum HideBotsMode implements ModeOption {
    NEVER("Never"),
    ALWAYS("Always"),
    PIT_ONLY("Pit only");

    private final String name;

    HideBotsMode(String name) {
        this.name = name;
    }

    @Override
    public String getName() {
        return name;
    }
}
