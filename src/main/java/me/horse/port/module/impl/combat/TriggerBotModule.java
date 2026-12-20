package me.horse.port.module.impl.combat;

import me.horse.port.module.Category;
import me.horse.port.module.Module;

public final class TriggerBotModule extends Module {
    public static TriggerBotModule INSTANCE;
    public TriggerBotModule() { super("Trigger Bot", Category.COMBAT); INSTANCE = this; }
}
