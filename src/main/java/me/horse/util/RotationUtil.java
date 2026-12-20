package me.horse.util;

import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;

public final class RotationUtil implements MC {
    private RotationUtil() {
    }

    public static Vec3 eyes() {
        return new Vec3(mc.thePlayer.posX, mc.thePlayer.posY + mc.thePlayer.getEyeHeight(), mc.thePlayer.posZ);
    }

    public static float[] to(Vec3 from, Vec3 to) {
        double dx = to.xCoord - from.xCoord;
        double dy = to.yCoord - from.yCoord;
        double dz = to.zCoord - from.zCoord;
        double flat = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90;
        float pitch = (float) -Math.toDegrees(Math.atan2(dy, flat));
        return new float[]{yaw, MathHelper.clamp_float(pitch, -90, 90)};
    }

    public static float[] to(Vec3 point) {
        return to(eyes(), point);
    }

    public static Vec3 look(float yaw, float pitch) {
        float yr = -yaw * (float) Math.PI / 180 - (float) Math.PI;
        float pr = -pitch * (float) Math.PI / 180;
        float cp = -MathHelper.cos(pr);
        return new Vec3(MathHelper.sin(yr) * cp, MathHelper.sin(pr), MathHelper.cos(yr) * cp);
    }

    public static Vec3 closest(AxisAlignedBB box, Vec3 from) {
        return new Vec3(
                MathHelper.clamp_double(from.xCoord, box.minX, box.maxX),
                MathHelper.clamp_double(from.yCoord, box.minY, box.maxY),
                MathHelper.clamp_double(from.zCoord, box.minZ, box.maxZ));
    }

    public static AxisAlignedBB hitbox(Entity e) {
        double b = e.getCollisionBorderSize();
        return e.getEntityBoundingBox().expand(b, b, b);
    }

    // distance from our eyes to the nearest point of their hitbox, same as reach checks
    public static double distance(Entity e) {
        Vec3 eyes = eyes();
        return closest(hitbox(e), eyes).distanceTo(eyes);
    }

    public static float yawDiff(float a, float b) {
        return MathHelper.wrapAngleTo180_float(a - b);
    }

    public static float angleTo(Entity e, float yaw, float pitch) {
        float[] rot = to(e.getPositionVector().addVector(0, e.getEyeHeight() / 2, 0));
        float dy = Math.abs(yawDiff(rot[0], yaw));
        float dp = Math.abs(rot[1] - pitch);
        return (float) Math.sqrt(dy * dy + dp * dp);
    }

    public static float yawTo(Entity e) {
        return Math.abs(yawDiff(to(e.getPositionVector())[0], mc.thePlayer.rotationYaw));
    }

    public static float gcd() {
        float f = mc.gameSettings.mouseSensitivity * 0.6f + 0.2f;
        return f * f * f * 1.2f;
    }

    // snaps a rotation change to what the mouse could actually produce
    public static float[] fix(float[] rot, float[] last) {
        float g = gcd();
        float dy = yawDiff(rot[0], last[0]);
        float dp = rot[1] - last[1];
        float yaw = last[0] + Math.round(dy / g) * g;
        float pitch = last[1] + Math.round(dp / g) * g;
        return new float[]{yaw, MathHelper.clamp_float(pitch, -90, 90)};
    }

    public static float[] limit(float[] from, float[] to, float yawSpeed, float pitchSpeed) {
        float dy = yawDiff(to[0], from[0]);
        float dp = to[1] - from[1];
        dy = MathHelper.clamp_float(dy, -yawSpeed, yawSpeed);
        dp = MathHelper.clamp_float(dp, -pitchSpeed, pitchSpeed);
        return new float[]{from[0] + dy, MathHelper.clamp_float(from[1] + dp, -90, 90)};
    }

    public static boolean hits(Entity e, float yaw, float pitch, double range) {
        Vec3 eyes = eyes();
        AxisAlignedBB box = hitbox(e);
        if (box.isVecInside(eyes)) {
            return true;
        }
        Vec3 end = eyes.add(scale(look(yaw, pitch), range));
        MovingObjectPosition hit = box.calculateIntercept(eyes, end);
        return hit != null && hit.hitVec.distanceTo(eyes) <= range;
    }

    public static boolean canSee(Vec3 point) {
        MovingObjectPosition hit = mc.theWorld.rayTraceBlocks(eyes(), point, false, true, false);
        return hit == null || hit.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK;
    }

    public static boolean canSee(Entity e) {
        AxisAlignedBB b = e.getEntityBoundingBox();
        double cx = (b.minX + b.maxX) / 2;
        double cz = (b.minZ + b.maxZ) / 2;
        return canSee(new Vec3(cx, b.maxY - 0.1, cz)) || canSee(new Vec3(cx, (b.minY + b.maxY) / 2, cz))
                || canSee(new Vec3(cx, b.minY + 0.1, cz));
    }

    public static MovingObjectPosition rayBlocks(float yaw, float pitch, double range) {
        Vec3 eyes = eyes();
        return mc.theWorld.rayTraceBlocks(eyes, eyes.add(scale(look(yaw, pitch), range)), false, false, true);
    }

    public static Vec3 scale(Vec3 v, double s) {
        return new Vec3(v.xCoord * s, v.yCoord * s, v.zCoord * s);
    }
}
