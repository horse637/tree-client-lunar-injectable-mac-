package me.horse.ui;

import me.horse.setting.Bindable;
import org.lwjgl.input.Keyboard;

public final class KeyBinder {
    private static Bindable target;

    private KeyBinder() {
    }

    public static void toggle(Bindable bindable) {
        target = target == bindable ? null : bindable;
    }

    public static boolean isBinding(Bindable bindable) {
        return target == bindable;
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

    // middle and side buttons bind, left and right still click
    public static boolean handleMouse(int button) {
        if (target == null || button < 2) return false;
        target.setKey(button - 100);
        target = null;
        return true;
    }

    public static String name(int key) {
        if (key < 0) return key == -98 ? "Middle" : "Mouse " + (key + 101);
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
