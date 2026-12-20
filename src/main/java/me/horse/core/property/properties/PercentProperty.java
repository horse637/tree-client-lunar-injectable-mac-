package me.horse.core.property.properties;

import me.horse.core.property.Property;
import me.horse.setting.NumberSetting;

import java.util.function.BooleanSupplier;

public class PercentProperty extends NumberSetting implements Property<Integer> {
    public PercentProperty(String name, Integer value) {
        this(name, value, null);
    }

    public PercentProperty(String name, Integer value, BooleanSupplier visibleCheck) {
        this(name, value, 0, 100, visibleCheck);
    }

    public PercentProperty(String name, Integer value, Integer minimum, Integer maximum, BooleanSupplier visibleCheck) {
        super(Property.pretty(name), value, minimum, maximum, 1);
        unit("%");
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
