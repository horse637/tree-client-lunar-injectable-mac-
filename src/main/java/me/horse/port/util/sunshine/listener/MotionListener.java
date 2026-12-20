package me.horse.port.util.sunshine.listener;
import me.horse.port.util.sunshine.tracker.TrackedPosition;
public interface MotionListener extends CheckListener {
    void onJump(TrackedPosition from, TrackedPosition to, double motion);
}
