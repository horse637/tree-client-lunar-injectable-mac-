package me.horse.core.module.modules;

import me.horse.core.module.Module;
import me.horse.core.property.properties.PercentProperty;

public class NoHurtCam extends Module {
    public final PercentProperty multiplier = new PercentProperty("multiplier", 0);

    public NoHurtCam() {
        super("NoHurtCam", false, 0, true);
    }
}
