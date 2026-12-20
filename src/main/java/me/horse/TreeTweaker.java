package me.horse;

import net.weavemc.api.Tweaker;

import java.lang.instrument.Instrumentation;

// weave's own api hooks expect vanilla runTick and crash on lunar's, we don't use them anyway
public final class TreeTweaker implements Tweaker {
    @Override
    public void tweak(Instrumentation inst) {
        System.setProperty("weave.api.minecraft.enabled", "false");
        // temporary: dumps the patched classes to .mixin.out so we can see which injections land on lunar
        System.setProperty("mixin.debug.export", "true");
        System.setProperty("mixin.debug.countInjections", "true");
    }
}
