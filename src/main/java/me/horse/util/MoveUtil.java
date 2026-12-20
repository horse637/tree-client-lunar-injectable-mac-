package me.horse.util;

public final class MoveUtil implements MC {
    private MoveUtil() {
    }

    public static boolean moving() {
        return mc.thePlayer.movementInput.moveForward != 0 || mc.thePlayer.movementInput.moveStrafe != 0;
    }

    public static double speed() {
        return Math.hypot(mc.thePlayer.motionX, mc.thePlayer.motionZ);
    }

    // yaw we're walking towards based on keys, not where we look
    public static float direction() {
        float yaw = mc.thePlayer.rotationYaw;
        float forward = mc.thePlayer.movementInput.moveForward;
        float strafe = mc.thePlayer.movementInput.moveStrafe;
        if (forward < 0) yaw += 180;
        float mul = forward < 0 ? -0.5f : forward > 0 ? 0.5f : 1;
        if (strafe > 0) yaw -= 90 * mul;
        if (strafe < 0) yaw += 90 * mul;
        return yaw;
    }

    public static void multiply(double factor) {
        mc.thePlayer.motionX *= factor;
        mc.thePlayer.motionZ *= factor;
    }

    public static boolean diagonal() {
        return mc.thePlayer.movementInput.moveForward != 0 && mc.thePlayer.movementInput.moveStrafe != 0;
    }
}
