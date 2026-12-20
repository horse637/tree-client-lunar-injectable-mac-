package me.horse.port.util.sunshine.listener;
import me.horse.port.util.sunshine.tracker.TrackedPosition;
public interface MovementListener extends CheckListener {
    void onMovement(TrackedPosition from, TrackedPosition to);
}
