package me.horse.mixin.port;

import me.horse.port.event.EventBus;
import me.horse.port.event.SlotRenderEvent;
import me.horse.port.mc.PlayerPatch;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;
import org.lwjgl.input.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GuiContainer.class, priority = 1010)
public abstract class PortGuiContainer {
    @Inject(method = "drawSlot", at = @At("HEAD"))
    private void tree$slot(Slot slot, CallbackInfo ci) {
        if (!PlayerPatch.on()) return;
        GuiContainer gui = (GuiContainer) (Object) this;
        int x = Mouse.getX() * gui.width / gui.mc.displayWidth;
        int y = gui.height - Mouse.getY() * gui.height / gui.mc.displayHeight - 1;
        EventBus.post(new SlotRenderEvent(slot, new ScaledResolution(gui.mc), gui, gui.guiLeft, gui.guiTop, x, y));
    }
}
