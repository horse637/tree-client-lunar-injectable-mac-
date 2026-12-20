package me.horse.port.event;

import me.horse.port.util.rotation.RotationAware;

public final class JumpMotionEvent extends Event implements RotationAware {
    public float yaw;
    public boolean sprintImpulse;
    public boolean pre;

    public JumpMotionEvent(float yaw, boolean sprintImpulse, boolean pre) {
        this.yaw = yaw;
        this.sprintImpulse = sprintImpulse;
        this.pre = pre;
    }
}
