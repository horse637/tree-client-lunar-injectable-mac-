package me.horse.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import java.util.Arrays;
import java.util.List;

public class ModeSetting extends Setting<String> {
    private final List<String> modes;

    public ModeSetting(String name, String value, String... modes) {
        super(name, value);
        this.modes = Arrays.asList(modes);
    }

    @Override
    public void set(String value) {
        if (modes.contains(value)) {
            super.set(value);
        }
    }

    public boolean is(String mode) {
        return value.equalsIgnoreCase(mode);
    }

    public void cycle(boolean forward) {
        int size = modes.size();
        int index = (modes.indexOf(value) + (forward ? 1 : size - 1)) % size;
        super.set(modes.get(index));
    }

    public List<String> getModes() {
        return modes;
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(value);
    }

    @Override
    public void fromJson(JsonElement json) {
        set(json.getAsString());
    }
}
