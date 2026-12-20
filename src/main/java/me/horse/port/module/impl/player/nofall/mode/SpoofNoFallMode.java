package me.horse.port.module.impl.player.nofall.mode;
import me.horse.port.event.EventHandler;
import me.horse.port.event.MotionEvent;
import me.horse.port.module.impl.player.nofall.*;
import me.horse.port.setting.BooleanSetting;
import me.horse.port.util.WorldUtil;
public final class SpoofNoFallMode extends NoFallMode {
    public final BooleanSetting noGround;
    public SpoofNoFallMode(NoFallModule module) {
        super(module, "Spoof");
        noGround = new BooleanSetting(module, "No ground", false,
                () -> {
                    return !(module.mode.getValue() instanceof SpoofNoFallMode);
                });
    }
    @EventHandler(priority = -7) public void onMotion(MotionEvent event) {
        if (!isActive() || !event.pre) return;
        if (noGround.isEnabled()) {
            event.onGround = false;
        } else if (mc.thePlayer.fallDistance - module.lastFallDistance >= WorldUtil.safeFallDistance(mc.thePlayer)) {
            module.lastFallDistance = mc.thePlayer.fallDistance;
            event.onGround = true;
        }
    }

}
