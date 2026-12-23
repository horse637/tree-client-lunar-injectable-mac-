package me.horse.setting;

import com.google.gson.JsonElement;

import java.util.function.BooleanSupplier;

public abstract class Setting<T> {
    private final String name;
    private final T defaultValue;
    protected T value;
    private BooleanSupplier visibility = () -> true;
    private String group;
    private String id;
    private Runnable onChange;

    protected Setting(String name, T value) {
        this.name = name;
        this.defaultValue = value;
        this.value = value;
    }

    public String getName() {
        return name;
    }

    // key used in the config files, the name unless a module has two settings called the same
    public String getId() {
        return id == null ? name : id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public T get() {
        return value;
    }

    public void set(T value) {
        this.value = value;
        if (onChange != null) onChange.run();
    }

    public void onChange(Runnable onChange) {
        this.onChange = onChange;
    }

    public void reset() {
        set(defaultValue);
    }

    public String getGroup() {
        return group;
    }

    public void setGroup(String group) {
        this.group = group;
    }

    public boolean isVisible() {
        return visibility.getAsBoolean();
    }

    @SuppressWarnings("unchecked")
    public <S extends Setting<T>> S visibleWhen(BooleanSupplier visibility) {
        this.visibility = visibility;
        return (S) this;
    }

    public abstract JsonElement toJson();

    public abstract void fromJson(JsonElement json);
}
