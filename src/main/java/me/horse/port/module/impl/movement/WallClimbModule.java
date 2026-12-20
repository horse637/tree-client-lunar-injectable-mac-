package me.horse.port.module.impl.movement;

import me.horse.port.module.Module;
import me.horse.port.module.Category;

public final class WallClimbModule extends Module {
    public static WallClimbModule INSTANCE;
    public WallClimbModule() { super("WallClimb", Category.MOVEMENT); INSTANCE = this; }
}
