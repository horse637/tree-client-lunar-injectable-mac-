package me.horse.mixin;

import me.horse.core.Core;
import me.horse.core.event.events.SwapItemEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(KeyBinding.class)
public abstract class MixinKeyBinding {
    @Final
    @Shadow
    private String keyDescription;

    @Inject(method = "isPressed", at = @At("RETURN"), cancellable = true)
    private void onIsPressed(CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue() || Core.eventManager == null) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        for (int slot = 0; slot < 9; ++slot) {
            if (mc.gameSettings.keyBindsHotbar[slot].getKeyDescription().equals(this.keyDescription)) {
                SwapItemEvent event = new SwapItemEvent(slot, 0);
                Core.eventManager.call(event);
                if (event.isCancelled()) {
                    cir.setReturnValue(false);
                }
            }
        }
    }
}
