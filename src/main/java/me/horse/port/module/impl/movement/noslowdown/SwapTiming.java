package me.horse.port.module.impl.movement.noslowdown;

import me.horse.port.setting.ModeOption;

public enum SwapTiming implements ModeOption {
    ONCE("Once"), BLINK("Blink"), CONSTANT("Constant");
    private final String name;

    SwapTiming(String name) {
        this.name = name;
    }

    @Override
    public String getName() {
        return name;
    }

}
