package me.horse.core.module.modules;

import me.horse.core.event.EventTarget;
import me.horse.core.event.events.TickEvent;
import me.horse.mixin.IAccessorEntityLivingBase;
import me.horse.core.module.Module;
import me.horse.core.property.properties.IntProperty;
import net.minecraft.client.Minecraft;

public class NoJumpDelay extends Module {
    private static final Minecraft mc = Minecraft.getMinecraft();
    public final IntProperty delay = new IntProperty("delay", 3, 0, 8);

    public NoJumpDelay() {
        super("NoJumpDelay", false, 0);
    }

    @EventTarget(priority = 100)
    public void onTick(TickEvent event) {
        if (!this.isEnabled()) {
            return;
        }
        ((IAccessorEntityLivingBase) mc.thePlayer).tree$setJumpTicks(
            Math.min(((IAccessorEntityLivingBase) mc.thePlayer).tree$getJumpTicks(), this.delay.getValue() + 1)
        );
    }

    @Override
    public String[] suffix() {
        return new String[]{this.delay.getValue().toString()};
    }
}
