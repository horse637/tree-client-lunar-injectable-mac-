package me.horse.core.property.properties;

import me.horse.core.property.Property;
import me.horse.setting.NumberSetting;

import java.util.function.BooleanSupplier;

public class FloatProperty extends NumberSetting implements Property<Float> {
    public FloatProperty(String name, Float value, Float minimum, Float maximum) {
        this(name, value, minimum, maximum, null);
    }

    public FloatProperty(String name, Float value, Float minimum, Float maximum, BooleanSupplier visibleCheck) {
        super(Property.pretty(name), value, minimum, maximum, maximum - minimum > 10 ? 0.1 : 0.01);
        Property.visible(this, visibleCheck);
    }

    @Override
    public Float getValue() {
        return getFloat();
    }

    @Override
    public boolean setValue(Float value) {
        set(value.doubleValue());
        return true;
    }
}
