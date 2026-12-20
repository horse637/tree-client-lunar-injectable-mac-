package me.horse.core.property.properties;

import me.horse.core.property.Property;
import me.horse.setting.StringSetting;

import java.util.function.BooleanSupplier;

public class TextProperty extends StringSetting implements Property<String> {
    public TextProperty(String name, String value) {
        this(name, value, null);
    }

    public TextProperty(String name, String value, BooleanSupplier visibleCheck) {
        super(Property.pretty(name), value);
        Property.visible(this, visibleCheck);
    }

    @Override
    public String getValue() {
        return get();
    }

    @Override
    public boolean setValue(String value) {
        set(value);
        return true;
    }
}
