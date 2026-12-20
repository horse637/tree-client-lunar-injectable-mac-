package me.horse.ui;

import me.horse.module.Module;
import org.lwjgl.input.Keyboard;

public final class KeyBinder {
    private static Module target;

    private KeyBinder() {
    }

    public static void toggle(Module module) {
        target = target == module ? null : module;
    }

    public static boolean isBinding(Module module) {
        return target == module;
    }

    public static void cancel() {
        target = null;
    }

    // esc cancels, backspace/delete clears
    public static boolean handle(int key) {
        if (target == null) return false;
        if (key == Keyboard.KEY_BACK || key == Keyboard.KEY_DELETE) {
            target.setKey(Keyboard.KEY_NONE);
        } else if (key != Keyboard.KEY_ESCAPE) {
            target.setKey(key);
        }
        target = null;
        return true;
    }

    public static String name(int key) {
        if (key == Keyboard.KEY_NONE) return "None";
        String name = Keyboard.getKeyName(key);
        if (name == null) return "#" + key;
        switch (name) {
            case "RSHIFT": return "R-Shift";
            case "LSHIFT": return "L-Shift";
            case "RCONTROL": return "R-Ctrl";
            case "LCONTROL": return "L-Ctrl";
            case "RMENU": return "R-Alt";
            case "LMENU": return "L-Alt";
            case "LMETA": return "L-Cmd";
            case "RMETA": return "R-Cmd";
            case "GRAVE": return "`";
            default:
                return name.length() <= 1 ? name : name.charAt(0) + name.substring(1).toLowerCase();
        }
    }
}
