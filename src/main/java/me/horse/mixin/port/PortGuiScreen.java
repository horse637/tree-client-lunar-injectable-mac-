package me.horse.mixin.port;

import me.horse.port.bind.BindMode;
import me.horse.port.event.EventBus;
import me.horse.port.event.InventoryKeyEvent;
import me.horse.port.event.ScreenKeyEvent;
import me.horse.port.event.ScreenMouseClickEvent;
import me.horse.port.mc.PlayerPatch;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GuiScreen.class, priority = 1010)
public abstract class PortGuiScreen {
    @Inject(method = "handleKeyboardInput", at = @At("HEAD"), cancellable = true)
    private void tree$key(CallbackInfo ci) {
        if (!PlayerPatch.on() || !Keyboard.getEventKeyState()) return;
        int code = Keyboard.getEventKey() == 0 ? Keyboard.getEventCharacter() + 256 : Keyboard.getEventKey();
        if (EventBus.post(new InventoryKeyEvent(code)).isCancelled()) {
            ci.cancel();
            return;
        }
        if (EventBus.post(new ScreenKeyEvent(true, Keyboard.getEventCharacter(), Keyboard.getEventKey())).isCancelled()) {
            ci.cancel();
            ((GuiScreen) (Object) this).mc.dispatchKeypresses();
        }
    }

    @Inject(method = "handleKeyboardInput", at = @At("RETURN"))
    private void tree$keyDone(CallbackInfo ci) {
        if (!PlayerPatch.on() || ci.isCancelled() || !Keyboard.getEventKeyState()) return;
        EventBus.post(new ScreenKeyEvent(false, Keyboard.getEventCharacter(), Keyboard.getEventKey()));
    }

    @Inject(method = "handleMouseInput", at = @At("HEAD"), cancellable = true)
    private void tree$mouse(CallbackInfo ci) {
        if (!PlayerPatch.on()) return;
        GuiScreen screen = (GuiScreen) (Object) this;
        if (screen.mc == null || screen.mc.displayWidth == 0 || screen.mc.displayHeight == 0) return;
        float x = (float) Mouse.getEventX() * screen.width / screen.mc.displayWidth;
        float y = screen.height - (float) Mouse.getEventY() * screen.height / screen.mc.displayHeight - 1.0F;
        ScreenMouseClickEvent event = new ScreenMouseClickEvent(Mouse.getEventButtonState() ? BindMode.PRESSED : BindMode.RELEASED, x, y, Mouse.getEventButton());
        if (EventBus.post(event).isCancelled()) ci.cancel();
    }
}
