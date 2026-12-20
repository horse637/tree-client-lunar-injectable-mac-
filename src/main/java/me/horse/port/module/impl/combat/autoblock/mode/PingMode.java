package me.horse.port.module.impl.combat.autoblock.mode;

import me.horse.port.setting.ModeOption;

public enum PingMode implements ModeOption {
    AUTOMATIC("Automatic"),
    STATIC("Static");

    private final String name;

    PingMode(String name) {
        this.name = name;
    }

    @Override
    public String getName() {
        return name;
    }
}
