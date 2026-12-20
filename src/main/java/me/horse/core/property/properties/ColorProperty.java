package me.horse.core.property.properties;

import me.horse.core.property.Property;
import me.horse.setting.ColorSetting;

import java.util.function.BooleanSupplier;

// stored with full alpha for our picker, handed out as plain rgb
public class ColorProperty extends ColorSetting implements Property<Integer> {
    public ColorProperty(String name, Integer color) {
        this(name, color, null);
    }

    public ColorProperty(String name, Integer color, BooleanSupplier visibleCheck) {
        super(Property.pretty(name), 0xFF000000 | color);
        Property.visible(this, visibleCheck);
    }

    @Override
    public Integer getValue() {
        return get() & 0xFFFFFF;
    }

    @Override
    public boolean setValue(Integer value) {
        set(0xFF000000 | value);
        return true;
    }
}
