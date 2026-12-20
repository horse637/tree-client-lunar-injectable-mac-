package me.horse.mixin;

import me.horse.hook.Hooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// lunar ships forge's hud class, which replaces GuiIngame's overlay without calling it
@Pseudo
@Mixin(targets = "net.minecraftforge.client.GuiIngameForge")
public abstract class MixinGuiIngameForge {
    @Inject(method = "renderGameOverlay", at = @At("RETURN"), remap = false)
    private void onRenderGameOverlay(float partialTicks, CallbackInfo ci) {
        Hooks.overlay("GuiIngameForge", partialTicks);
    }
}
