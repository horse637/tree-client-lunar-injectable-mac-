package me.horse.port.module.impl.player.nofall.mode;

import me.horse.port.event.EventHandler;
import me.horse.port.event.MotionEvent;
import me.horse.port.module.impl.player.nofall.NoFallMode;
import me.horse.port.module.impl.player.nofall.NoFallModule;
import me.horse.port.util.WorldUtil;

public final class RewoundNoFallMode extends NoFallMode {
    public RewoundNoFallMode(NoFallModule module) {
        super(module, "Rewound");
    }

    @EventHandler(priority = -6)
    public void onMotion(MotionEvent event) {
        if (!isActive() || !event.pre || !module.canUse()) return;
        int safeFall = WorldUtil.safeFallDistance(mc.thePlayer);
        if (mc.thePlayer.fallDistance - module.lastFallDistance >= (double) safeFall + mc.thePlayer.motionY) {
            event.onGround = true;
            module.lastFallDistance = mc.thePlayer.fallDistance;
        }
    }
}
