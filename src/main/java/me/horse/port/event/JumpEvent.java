package me.horse.port.event;

import me.horse.port.module.impl.movement.scaffold.ScaffoldModule;
import me.horse.port.util.MovementUtil;

public final class JumpEvent extends CancellableEvent {

    public static boolean isJumpCancelled() {
        if (ScaffoldModule.INSTANCE != null && ScaffoldModule.INSTANCE.isEnabled()) {
            ScaffoldModule.INSTANCE.onJump(new JumpEvent());
        }
        return MovementUtil.isAutoJumping();
    }
}
