package me.horse.port.property;

import me.horse.port.module.Category;
import me.horse.port.module.Module;

public final class GlobalPropertiesModule extends Module {
    public Object field32;

    public GlobalPropertiesModule() {
        super("(Hidden) Global Properties", Category.EXPLOITS);
        setHidden(false);
    }

}
