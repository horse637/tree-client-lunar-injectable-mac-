package me.horse.event.impl;

import me.horse.event.Event;

public final class MoveInputEvent extends Event {
    public float forward;
    public float strafe;
    public boolean jump;
    public boolean sneak;

    public MoveInputEvent(float forward, float strafe, boolean jump, boolean sneak) {
        this.forward = forward;
        this.strafe = strafe;
        this.jump = jump;
        this.sneak = sneak;
    }
}
