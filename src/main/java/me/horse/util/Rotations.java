package me.horse.util;

import me.horse.event.Listener;
import me.horse.event.Subscribe;
import me.horse.event.impl.MoveInputEvent;
import me.horse.event.impl.WorldLoadEvent;

// silent rotations. modules call set() during UpdateEvent PRE every tick they want control
public final class Rotations implements MC {
    public static final Rotations INSTANCE = new Rotations();

    private static float[] target;
    private static float[] current;
    private static float[] server = {0, 0};
    private static boolean requested;
    private static boolean moveFix;
    private static boolean strict;
    private static boolean active;
    private static float returnSpeed = 180;
    // above every core module so our own rotations (clutch, displace, freelook) win
    private static final int PRIORITY = 6;

    private Rotations() {
    }

    public static void set(float[] rotation, boolean fixMovement) {
        set(rotation, fixMovement, 180);
    }

    public static void set(float[] rotation, boolean fixMovement, float speedBack) {
        set(rotation, fixMovement, speedBack, false);
    }

    // strict = no key remap, you just move where the server thinks you're facing
    public static void set(float[] rotation, boolean fixMovement, float speedBack, boolean strictFix) {
        target = rotation;
        moveFix = fixMovement;
        strict = strictFix;
        returnSpeed = speedBack;
        requested = true;
    }

    public static boolean isActive() {
        return active;
    }

    public static float yaw() {
        return active ? current[0] : mc.thePlayer.rotationYaw;
    }

    public static float pitch() {
        return active ? current[1] : mc.thePlayer.rotationPitch;
    }

    // what the server last saw from us
    public static float[] server() {
        return server.clone();
    }

    private static boolean fixing() {
        return active && moveFix;
    }

    // runs right after our modules got their UpdateEvent, hands the result to the core rotation pipeline
    public static void apply(me.horse.core.event.events.UpdateEvent e) {
        server = new float[]{e.getLastYaw(), e.getLastPitch()};
        float[] cam = {mc.thePlayer.rotationYaw, mc.thePlayer.rotationPitch};
        if (requested) {
            current = RotationUtil.fix(target, active ? current : server);
            active = true;
        } else if (active) {
            // ease back to the camera instead of snapping, a snap looks awful server side
            float[] next = RotationUtil.limit(current, cam, returnSpeed, returnSpeed);
            if (Math.abs(RotationUtil.yawDiff(next[0], cam[0])) < 1 && Math.abs(next[1] - cam[1]) < 1) {
                active = false;
            } else {
                current = RotationUtil.fix(next, current);
            }
        }
        // easing back yields to anything else that wants to rotate
        int priority = requested ? PRIORITY : 0;
        requested = false;
        if (!active) return;
        e.setRotation(current[0], current[1], priority);
        if (moveFix) e.setMoveYaw(current[0], priority);
    }

    @Subscribe(priority = Subscribe.HIGHEST)
    private final Listener<MoveInputEvent> onInput = e -> {
        if (!fixing() || strict || e.forward == 0 && e.strafe == 0) {
            return;
        }
        // pick the key combo that moves us closest to where the camera wants to go
        float cam = (float) Math.toRadians(mc.thePlayer.rotationYaw);
        float yaw = (float) Math.toRadians(current[0]);
        double wx = e.strafe * Math.cos(cam) - e.forward * Math.sin(cam);
        double wz = e.forward * Math.cos(cam) + e.strafe * Math.sin(cam);
        float mag = Math.max(Math.abs(e.forward), Math.abs(e.strafe));
        double best = -2;
        float bf = 0, bs = 0;
        for (int f = -1; f <= 1; f++) {
            for (int s = -1; s <= 1; s++) {
                if (f == 0 && s == 0) continue;
                double x = s * Math.cos(yaw) - f * Math.sin(yaw);
                double z = f * Math.cos(yaw) + s * Math.sin(yaw);
                double dot = (x * wx + z * wz) / Math.sqrt(x * x + z * z) / Math.sqrt(wx * wx + wz * wz);
                if (dot > best) {
                    best = dot;
                    bf = f;
                    bs = s;
                }
            }
        }
        e.forward = bf * mag;
        e.strafe = bs * mag;
    };

    @Subscribe
    private final Listener<WorldLoadEvent> onWorld = e -> {
        active = false;
        requested = false;
    };
}
