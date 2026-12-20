package me.horse.port.util.sunshine.check.movement;
import me.horse.port.util.sunshine.*;
import me.horse.port.util.sunshine.check.SunshineCheck;
import me.horse.port.util.sunshine.listener.MotionListener;
import me.horse.port.util.sunshine.tracker.TrackedPosition;
import me.horse.port.util.sunshine.CheckCategory;
public class JumpMotionCheck extends SunshineCheck implements MotionListener {
    public JumpMotionCheck() { super("Motion", "Detects modified jump motion (0.42D)"); }
    @Override public void onJump(TrackedPosition from, TrackedPosition to, double motion) {
        if (motion == 0.4199999868869781) return;
        fail(new ViolationDetails(motion == 0.42 ? CheckCategory.KICK : CheckCategory.ALERT)
                .put("motion", motion).put("from", from).put("to", to));
    }
}
