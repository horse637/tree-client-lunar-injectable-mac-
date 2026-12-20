package me.horse.event.impl;

import me.horse.event.Event;
import me.horse.event.Stage;

// wraps onUpdateWalkingPlayer. PRE values are what gets sent to the server
public final class MotionEvent extends Event {
    private final Stage stage;
    private float yaw;
    private float pitch;
    private boolean onGround;

    public MotionEvent(Stage stage, float yaw, float pitch, boolean onGround) {
        this.stage = stage;
        this.yaw = yaw;
        this.pitch = pitch;
        this.onGround = onGround;
    }

    public boolean isPre() {
        return stage.isPre();
    }

    public float getYaw() {
        return yaw;
    }

    public void setYaw(float yaw) {
        this.yaw = yaw;
    }

    public float getPitch() {
        return pitch;
    }

    public void setPitch(float pitch) {
        this.pitch = pitch;
    }

    public boolean isOnGround() {
        return onGround;
    }

    public void setOnGround(boolean onGround) {
        this.onGround = onGround;
    }
}
