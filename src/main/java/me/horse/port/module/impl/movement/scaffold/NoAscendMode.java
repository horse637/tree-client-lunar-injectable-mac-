package me.horse.port.module.impl.movement.scaffold;

import me.horse.port.setting.ModeOption;

public enum NoAscendMode implements ModeOption {
    FLAT("Flat"),
    BUFFER("Buffer");

    private final String name;

    NoAscendMode(String name) {
        this.name = name;
    }

    @Override
    public String getName() {
        return this.name;
    }

}
