package me.horse.mixin.port;

import me.horse.port.Engine;
import me.horse.port.event.EventBus;
import me.horse.port.event.KeyBindingStateEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = KeyBinding.class, priority = 1010)
public abstract class PortKeyBinding {
    @Redirect(method = "onTick", at = @At(value = "FIELD", target = "Lnet/minecraft/client/settings/KeyBinding;pressTime:I", opcode = 181))
    private static void tree$queuePress(KeyBinding key, int value) {
        if (Engine.INSTANCE != null) {
            Minecraft mc = Minecraft.getMinecraft();
            // slowed timer: don't stack presses
            if (mc != null && mc.timer != null && mc.timer.timerSpeed < 1.0F && key.pressTime >= 1) return;
            if (EventBus.post(new KeyBindingStateEvent(key, key.pressed, true)).isCancelled()) return;
        }
        key.pressTime = value;
    }

    @Redirect(method = "setKeyBindState", at = @At(value = "FIELD", target = "Lnet/minecraft/client/settings/KeyBinding;pressed:Z", opcode = 181))
    private static void tree$state(KeyBinding key, boolean pressed) {
        if (Engine.INSTANCE != null) {
            KeyBindingStateEvent event = EventBus.post(new KeyBindingStateEvent(key, pressed, false));
            if (event.isCancelled()) return;
            pressed = event.pressed;
        }
        key.pressed = pressed;
    }

    @Inject(method = "unPressAllKeys", at = @At("HEAD"))
    private static void tree$unpress(CallbackInfo ci) {
        if (Engine.mouseClickHelper == null) return;
        me.horse.port.mc.TickPatch.resetClicks();
    }

    @Inject(method = "isPressed", at = @At("RETURN"))
    private void tree$pressed(CallbackInfoReturnable<Boolean> cir) {
        KeyBinding key = (KeyBinding) (Object) this;
        if (cir.getReturnValue() && key.pressTime == 0 && Engine.inventoryStateTracker != null) {
            Engine.inventoryStateTracker.suppressedKeys.remove(key.keyCode);
        }
    }
}
