package me.horse.port.module.impl.combat;

import me.horse.port.module.Module;
import me.horse.port.module.Category;

public class AimAssistModule extends Module {
    public static AimAssistModule INSTANCE;
    public AimAssistModule() { super("Aim Assist", Category.COMBAT); INSTANCE = this; }
}
