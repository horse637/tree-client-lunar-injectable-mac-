package me.horse.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Timer;
import org.apache.logging.log4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Minecraft.class)
public interface IAccessorMinecraft {
    @Accessor("logger")
    Logger tree$getLogger();

    @Accessor("timer")
    Timer tree$getTimer();

    @Accessor("rightClickDelayTimer")
    int tree$getRightClickDelayTimer();

    @Accessor("rightClickDelayTimer")
    void tree$setRightClickDelayTimer(int delay);

    @Accessor("leftClickCounter")
    int tree$getLeftClickCounter();

    @Accessor("leftClickCounter")
    void tree$setLeftClickCounter(int value);

    @Invoker("clickMouse")
    void tree$callClickMouse();

    @Invoker("rightClickMouse")
    void tree$callRightClickMouse();
}
