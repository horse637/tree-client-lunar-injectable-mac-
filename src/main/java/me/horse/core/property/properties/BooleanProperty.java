package me.horse.core.property.properties;

import me.horse.core.property.Property;
import me.horse.setting.BooleanSetting;

import java.util.function.BooleanSupplier;

public class BooleanProperty extends BooleanSetting implements Property<Boolean> {
    public BooleanProperty(String name, Boolean value) {
        this(name, value, null);
    }

    public BooleanProperty(String name, Boolean value, BooleanSupplier visibleCheck) {
        super(Property.pretty(name), value);
        Property.visible(this, visibleCheck);
    }

    @Override
    public Boolean getValue() {
        return get();
    }

    @Override
    public boolean setValue(Boolean value) {
        set(value);
        return true;
    }
}
