package me.horse.core.module.modules;

import me.horse.core.module.Module;

public class AntiObfuscate extends Module {
    public AntiObfuscate() {
        super("AntiObfuscate", false, 0, true);
    }

    public String stripObfuscated(String text) {
        return text.replaceAll("\u00a7k", "");
    }
}
