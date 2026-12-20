package me.horse.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public class ColorSetting extends Setting<Integer> {
    private final int[] presets;

    public ColorSetting(String name, int value, int... presets) {
        super(name, value);
        this.presets = presets;
    }

    public int getRgb() {
        return value;
    }

    public int[] getPresets() {
        return presets;
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(String.format("#%06X", value & 0xFFFFFF));
    }

    @Override
    public void fromJson(JsonElement json) {
        String s = json.getAsString();
        set(0xFF000000 | Integer.parseInt(s.startsWith("#") ? s.substring(1) : s, 16));
    }
}
