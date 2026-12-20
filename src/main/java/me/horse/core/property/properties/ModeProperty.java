package me.horse.core.property.properties;

import me.horse.core.property.Property;
import me.horse.setting.ModeSetting;

import java.util.Arrays;
import java.util.function.BooleanSupplier;

public class ModeProperty extends ModeSetting implements Property<Integer> {
    private final String[] modes;

    public ModeProperty(String name, Integer value, String[] modes) {
        this(name, value, modes, null);
    }

    public ModeProperty(String name, Integer value, String[] modes, BooleanSupplier visibleCheck) {
        super(Property.pretty(name), Property.pretty(modes[value]), Arrays.stream(modes).map(Property::pretty).toArray(String[]::new));
        this.modes = modes;
        Property.visible(this, visibleCheck);
    }

    @Override
    public Integer getValue() {
        return getModes().indexOf(get());
    }

    @Override
    public boolean setValue(Integer value) {
        if (value < 0 || value >= modes.length) return false;
        set(getModes().get(value));
        return true;
    }

    public String getModeString() {
        int i = getValue();
        return i < 0 ? "" : modes[i];
    }

    public String[] getModeArray() {
        return modes.clone();
    }
}
