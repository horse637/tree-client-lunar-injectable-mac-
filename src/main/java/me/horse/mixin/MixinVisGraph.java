package me.horse.mixin;

import me.horse.core.Core;
import me.horse.core.module.modules.Chams;
import me.horse.core.module.modules.ViewClip;
import me.horse.core.module.modules.Xray;
import net.minecraft.client.renderer.chunk.SetVisibility;
import net.minecraft.client.renderer.chunk.VisGraph;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(VisGraph.class)
public abstract class MixinVisGraph {
    @Inject(method = "func_178606_a", at = @At("HEAD"), cancellable = true)
    private void onMarkOpaque(CallbackInfo ci) {
        if (Core.moduleManager == null) {
            return;
        }
        if (Core.moduleManager.modules.get(Chams.class).isEnabled()
            || Core.moduleManager.modules.get(ViewClip.class).isEnabled()
            || Core.moduleManager.modules.get(Xray.class).isEnabled()) {
            ci.cancel();
        }
    }

    @Inject(method = "computeVisibility", at = @At("HEAD"), cancellable = true)
    private void onComputeVisibility(CallbackInfoReturnable<SetVisibility> cir) {
        if (Core.moduleManager == null) {
            return;
        }
        if (Core.moduleManager.modules.get(Chams.class).isEnabled()
            || Core.moduleManager.modules.get(ViewClip.class).isEnabled()
            || Core.moduleManager.modules.get(Xray.class).isEnabled()) {
            SetVisibility visibility = new SetVisibility();
            visibility.setAllVisible(true);
            cir.setReturnValue(visibility);
        }
    }
}
