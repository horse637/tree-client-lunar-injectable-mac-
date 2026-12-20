package me.horse.mixin;

import net.minecraft.client.gui.GuiScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.io.IOException;

@Mixin(GuiScreen.class)
public interface IAccessorGuiScreen {
    @Invoker("mouseClicked")
    void tree$callMouseClicked(int mouseX, int mouseY, int button) throws IOException;
}
