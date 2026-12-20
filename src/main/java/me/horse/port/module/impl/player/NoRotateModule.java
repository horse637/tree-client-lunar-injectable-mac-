package me.horse.port.module.impl.player;

import me.horse.port.event.EventHandler;
import me.horse.port.event.TeleportEvent;
import me.horse.port.module.Category;
import me.horse.port.module.Module;
import me.horse.port.rotation.RotationMode;
import me.horse.port.rotation.RotationSetting;
import me.horse.port.rotation.handler.RenderRotationTracker;
import me.horse.port.rotation.handler.RotationHandler;
import me.horse.port.setting.BooleanSetting;
import me.horse.port.setting.ExpandSetting;
import me.horse.port.util.Vec2f;

public final class NoRotateModule extends Module {
    private final ExpandSetting rotations;
    public final RotationSetting rotation;
    public final BooleanSetting flagOnly;
    private Vec2f savedRotation;
    public static NoRotateModule INSTANCE;

    public NoRotateModule() {
        super("No Rotate", Category.PLAYER);
        INSTANCE = this;
        rotations = new ExpandSetting(this, "Rotations");
        rotation = new RotationSetting(rotations, RotationMode.INSTANT, null,
                RotationMode.LINEAR, RotationMode.DISTRIBUTED, RotationMode.STEP,
                RotationMode.ORGANIC, RotationMode.INSTANT);
        flagOnly = new BooleanSetting(this, "Flag only", true);
    }

    @EventHandler public void onTeleport(TeleportEvent event) {
        if (!isEnabled()) return;
        if (event.pre) {
            if (mc.thePlayer.addedToChunk && (!flagOnly.isEnabled()
                    || mc.thePlayer.getDistanceSq(event.x,
                    event.y, event.z) < 100.0)) {
                savedRotation = RenderRotationTracker.getRotation();
            }
            return;
        }
        if (savedRotation == null) return;
        RenderRotationTracker.INSTANCE.rotation = savedRotation;
        RotationHandler.rotate(rotation.createModel(), savedRotation.x, savedRotation.y);
        RotationHandler.INSTANCE.previous = new Vec2f(event.yaw, event.pitch);
        if (RotationHandler.INSTANCE.requested) {
            RotationHandler.INSTANCE.target = RenderRotationTracker.INSTANCE.rotation;
            RotationHandler.INSTANCE.requested = false;
        }
        savedRotation = null;
    }

    @Override public String getDescription() {
        return "Prevents the server from updating your rotations.";
    }
}
