package me.horse.port.module.impl.combat;
import me.horse.port.module.Category;
import me.horse.port.module.Module;
public final class NoClickDelayModule extends Module {
    public static NoClickDelayModule INSTANCE;
    public NoClickDelayModule() { super("No Click Delay", Category.COMBAT); INSTANCE = this; setHidden(false); }
}
