package me.horse.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Timer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Minecraft.class)
public interface AccessorMinecraft {
    @Accessor
    int getRightClickDelayTimer();

    @Accessor
    void setRightClickDelayTimer(int value);

    @Accessor
    int getLeftClickCounter();

    @Accessor
    void setLeftClickCounter(int value);

    @Accessor
    Timer getTimer();

    @Invoker
    void callClickMouse();

    @Invoker
    void callRightClickMouse();
}
