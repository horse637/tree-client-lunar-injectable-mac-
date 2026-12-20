package me.horse.port.util.sunshine.check.movement;
import me.horse.port.util.sunshine.*;
import me.horse.port.util.sunshine.check.SunshineCheck;
import me.horse.port.util.sunshine.listener.MotionListener;
import me.horse.port.util.sunshine.tracker.TrackedPosition;
import me.horse.port.util.sunshine.CheckCategory;
public final class GroundJumpCheck extends SunshineCheck implements MotionListener {
    public GroundJumpCheck() { super("Ground Jump", "Detects air jumps"); }
    @Override public void onJump(TrackedPosition from, TrackedPosition to, double motion) {
        if (from.yCoord % 0.015625 == 0.0) return;
        fail(new ViolationDetails(CheckCategory.ALERT).put("motion", motion).put("from", from).put("to", to));
    }
}
