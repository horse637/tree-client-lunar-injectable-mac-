package me.horse.mixin;

import me.horse.core.Core;
import me.horse.core.module.modules.ESP;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public abstract class MixinItemStack {
    @Inject(method = "hasEffect", at = @At("HEAD"), cancellable = true)
    private void onHasEffect(CallbackInfoReturnable<Boolean> cir) {
        if (Core.moduleManager != null) {
            ESP esp = (ESP) Core.moduleManager.modules.get(ESP.class);
            if (esp.isEnabled() && !esp.shouldRenderGlint()) {
                cir.setReturnValue(false);
            }
        }
    }
}
