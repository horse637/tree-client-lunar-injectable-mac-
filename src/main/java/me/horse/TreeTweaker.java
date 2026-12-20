package me.horse;

import net.weavemc.api.Tweaker;

import java.lang.instrument.Instrumentation;

// weave's own api hooks expect vanilla runTick and crash on lunar's, we don't use them anyway
public final class TreeTweaker implements Tweaker {
    @Override
    public void tweak(Instrumentation inst) {
        System.setProperty("weave.api.minecraft.enabled", "false");
    }
}
