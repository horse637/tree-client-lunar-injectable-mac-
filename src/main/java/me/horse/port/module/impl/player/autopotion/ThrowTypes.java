package me.horse.port.module.impl.player.autopotion;

import me.horse.port.setting.BooleanSetting;

public final class ThrowTypes {
    public final BooleanSetting enabled;
    public final int[] potionIds;

    public ThrowTypes(BooleanSetting enabled, int... potionIds) {
        this.enabled = enabled;
        this.potionIds = potionIds;
    }
}
