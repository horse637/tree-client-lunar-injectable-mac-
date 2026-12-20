package me.horse.hook;

import me.horse.core.Core;
import me.horse.core.event.events.HitBlockEvent;
import me.horse.core.event.events.LeftClickMouseEvent;
import me.horse.core.event.events.RightClickMouseEvent;
import me.horse.core.module.modules.NoHitDelay;
import net.minecraft.client.Minecraft;

// the engine runs its own copies of the click methods, so the hooks on the vanilla ones never fire. these stand in for them
public final class CoreClicks {
    private CoreClicks() {
    }

    public static boolean left(Minecraft mc) {
        if (Core.moduleManager != null && Core.moduleManager.modules.get(NoHitDelay.class).isEnabled()) {
            mc.leftClickCounter = 0;
        }
        if (Core.eventManager == null) return false;
        LeftClickMouseEvent event = new LeftClickMouseEvent();
        Core.eventManager.call(event);
        return event.isCancelled();
    }

    public static boolean right() {
        if (Core.eventManager == null) return false;
        RightClickMouseEvent event = new RightClickMouseEvent();
        Core.eventManager.call(event);
        return event.isCancelled();
    }

    public static boolean hitBlock(Minecraft mc) {
        if (Core.eventManager == null) return false;
        HitBlockEvent event = new HitBlockEvent();
        Core.eventManager.call(event);
        if (event.isCancelled()) {
            mc.playerController.resetBlockRemoving();
            return true;
        }
        return false;
    }
}
