package me.horse.core.property;

import me.horse.core.module.Module;

import java.util.function.BooleanSupplier;

// properties are our settings underneath, so the gui and config see them like any other
public interface Property<T> {
    String getName();

    T getValue();

    boolean setValue(T value);

    boolean isVisible();

    default void registerTo(Module module) {
        ((me.horse.setting.Setting<?>) this).onChange(() -> module.verifyValue(getName()));
    }

    static String pretty(String raw) {
        StringBuilder out = new StringBuilder();
        boolean upper = true;
        for (char c : raw.toCharArray()) {
            if (c == '-' || c == '_' || c == ' ') {
                out.append(' ');
                upper = true;
            } else {
                out.append(upper ? Character.toUpperCase(c) : Character.toLowerCase(c));
                upper = false;
            }
        }
        return out.toString();
    }

    static <S extends me.horse.setting.Setting<?>> S visible(S setting, BooleanSupplier check) {
        if (check != null) setting.visibleWhen(check);
        return setting;
    }
}
