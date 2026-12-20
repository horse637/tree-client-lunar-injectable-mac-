package me.horse.core.util;

import me.horse.mixin.IAccessorKeyBinding;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public final class KeyUtil {
    private KeyUtil() {
    }

    // what the player is actually holding, ignoring anything a module forced
    public static boolean physicallyDown(KeyBinding key) {
        int code = key.getKeyCode();
        if (code == 0) return false;
        return code < 0 ? Mouse.isButtonDown(code + 100) : Keyboard.isKeyDown(code);
    }

    public static void setPressed(KeyBinding key, boolean pressed) {
        ((IAccessorKeyBinding) key).tree$setPressed(pressed);
    }
}
