package me.horse.core.property.properties;

import me.horse.core.property.Property;
import me.horse.setting.NumberSetting;

import java.util.function.BooleanSupplier;

public class IntProperty extends NumberSetting implements Property<Integer> {
    public IntProperty(String name, Integer value, Integer minimum, Integer maximum) {
        this(name, value, minimum, maximum, null);
    }

    public IntProperty(String name, Integer value, Integer minimum, Integer maximum, BooleanSupplier visibleCheck) {
        super(Property.pretty(name), value, minimum, maximum, 1);
        Property.visible(this, visibleCheck);
    }

    @Override
    public Integer getValue() {
        return getInt();
    }

    @Override
    public boolean setValue(Integer value) {
        set(value.doubleValue());
        return true;
    }
}
