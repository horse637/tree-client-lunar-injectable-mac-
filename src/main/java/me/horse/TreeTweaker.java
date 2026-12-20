package me.horse;

import me.horse.hook.Widener;
import net.weavemc.api.Tweaker;

import java.io.InputStream;
import java.lang.instrument.Instrumentation;

// weave's own api hooks expect vanilla runTick and crash on lunar's, we don't use them anyway
public final class TreeTweaker implements Tweaker {
    @Override
    public void tweak(Instrumentation inst) {
        System.setProperty("weave.api.minecraft.enabled", "false");
        // temporary: dumps the patched classes to .mixin.out so we can see which injections land on lunar
        System.setProperty("mixin.debug.export", "true");
        try (InputStream in = TreeTweaker.class.getResourceAsStream("/tree-access.txt")) {
            if (in != null) inst.addTransformer(new Widener(in));
            else System.err.println("[Tree] tree-access.txt missing");
        } catch (Throwable t) {
            System.err.println("[Tree] widener setup failed: " + t);
        }
    }
}
