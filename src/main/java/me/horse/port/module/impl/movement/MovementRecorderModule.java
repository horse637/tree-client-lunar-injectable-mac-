package me.horse.port.module.impl.movement;

import me.horse.port.module.Category;
import me.horse.port.module.UtilityModule;

public final class MovementRecorderModule extends UtilityModule {
    public static MovementRecorderModule INSTANCE;
    private MovementRecorderModule() {
        super("Movement Recorder", Category.MOVEMENT);
        INSTANCE = this;
    }
}
