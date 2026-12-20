package me.horse.port.module.impl.combat;

import me.horse.port.anticheat.feature.Feature;
import me.horse.port.module.Module;
import me.horse.port.module.Category;
import me.horse.port.setting.NumberSetting;

public class ReachModule extends Module {
    public static ReachModule INSTANCE;
    public final NumberSetting range;
    public ReachModule() {
        super("Reach", Category.COMBAT);
        INSTANCE = this;
        range = new NumberSetting(this, "Range", 3.2, 3.0, 6.0, 0.05);
    }
    public double getReach(double original) {
        return isEnabled() && me.horse.port.anticheat.feature.Features.REACH.isAllowed() ? Math.max(original, range.getDouble()) : original;
    }
}
