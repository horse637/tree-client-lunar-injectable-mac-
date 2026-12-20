package me.horse.port.module.impl.movement.scaffold;

import me.horse.port.setting.ModeOption;

public enum TowerMovement implements ModeOption {
    NORMAL("Normal"),
    STOP("Stop"),
    CENTER("Center");

    private final String name;

    TowerMovement(String name) {
        this.name = name;
    }

    @Override
    public String getName() {
        return this.name;
    }

}
