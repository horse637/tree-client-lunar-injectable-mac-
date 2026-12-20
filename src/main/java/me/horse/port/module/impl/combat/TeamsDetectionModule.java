package me.horse.port.module.impl.combat;
import me.horse.port.module.Category;
import me.horse.port.module.Module;
public final class TeamsDetectionModule extends Module {
    public static TeamsDetectionModule INSTANCE;
    public TeamsDetectionModule() { super("Teams Detection", Category.COMBAT); INSTANCE = this; setHidden(false); toggle(true); }
    @Override public String getDescription() { return "When enabled, teammates will be filtered as friendly."; }
    @Override public String getAdditionalDescription() { return "This module may be unreliable on unsupported servers."; }
}
