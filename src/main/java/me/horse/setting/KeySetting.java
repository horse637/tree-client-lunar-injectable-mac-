package me.horse.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public class KeySetting extends Setting<Integer> implements Bindable {
    public KeySetting(String name, int key) {
        super(name, key);
    }

    @Override
    public int getKey() {
        return get();
    }

    @Override
    public void setKey(int key) {
        set(key);
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(get());
    }

    @Override
    public void fromJson(JsonElement json) {
        set(json.getAsInt());
    }
}
