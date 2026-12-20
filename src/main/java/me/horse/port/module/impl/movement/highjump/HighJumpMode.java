package me.horse.port.module.impl.movement.highjump;

import me.horse.port.setting.ModeOption;

public enum HighJumpMode implements ModeOption {
    REWOUND("Rewound");

    private final String name;

    HighJumpMode(String name) {
        this.name = name;
    }

    @Override
    public String getName() {
        return name;
    }
}
