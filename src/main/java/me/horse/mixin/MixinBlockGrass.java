package me.horse.mixin;

import me.horse.core.Core;
import me.horse.core.module.modules.Xray;
import net.minecraft.block.BlockGrass;
import net.minecraft.util.EnumWorldBlockLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockGrass.class)
public abstract class MixinBlockGrass {
    @Inject(method = "getBlockLayer", at = @At("HEAD"), cancellable = true)
    private void onGetBlockLayer(CallbackInfoReturnable<EnumWorldBlockLayer> cir) {
        if (Core.moduleManager == null) {
            return;
        }
        Xray xray = (Xray) Core.moduleManager.modules.get(Xray.class);
        if (xray.isEnabled()) {
            cir.setReturnValue(EnumWorldBlockLayer.TRANSLUCENT);
        }
    }
}
