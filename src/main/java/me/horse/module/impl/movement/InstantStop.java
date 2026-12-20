package me.horse.module.impl.movement;

import me.horse.event.Listener;
import me.horse.event.Subscribe;
import me.horse.event.impl.MoveInputEvent;
import me.horse.module.Category;
import me.horse.module.Module;
import me.horse.module.ModuleInfo;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;

// the tick you let go of W, press whichever back/strafe combo kills the most speed
@ModuleInfo(name = "InstantStop", description = "Stops instantly when you let go of your move keys", category = Category.MOVEMENT)
public final class InstantStop extends Module {
    private boolean wasForward;

    @Override
    protected void onDisable() {
        wasForward = false;
    }

    @Subscribe(priority = Subscribe.LOWEST)
    private final Listener<MoveInputEvent> onInput = e -> {
        if (!mc.inGameHasFocus) {
            wasForward = false;
            return;
        }
        boolean forward = e.forward > 0;
        if (forward || !wasForward) {
            wasForward = forward;
            return;
        }
        wasForward = false;
        if (!mc.thePlayer.onGround || e.forward != 0 || e.strafe != 0) return;

        // same friction math vanilla uses on the ground, minus sprint since going back drops it
        BlockPos below = new BlockPos(mc.thePlayer.posX, mc.thePlayer.getEntityBoundingBox().minY - 1, mc.thePlayer.posZ);
        float slip = mc.theWorld.getBlockState(below).getBlock().slipperiness * 0.91f;
        float factor = mc.thePlayer.getAIMoveSpeed() * (0.16277136f / (slip * slip * slip));
        if (mc.thePlayer.isSprinting()) factor /= 1.3f;
        double mx = mc.thePlayer.motionX, mz = mc.thePlayer.motionZ;
        double best = mx * mx + mz * mz;
        int pick = 2;
        float yaw = mc.thePlayer.rotationYaw * (float) Math.PI / 180;
        float sin = MathHelper.sin(yaw), cos = MathHelper.cos(yaw);
        for (int strafe = -1; strafe <= 1; strafe++) {
            float f = -0.98f, s = strafe * 0.98f;
            float k = factor / Math.max(1, MathHelper.sqrt_float(f * f + s * s));
            double nx = mx + (s * k * cos - f * k * sin);
            double nz = mz + (f * k * cos + s * k * sin);
            double sq = nx * nx + nz * nz;
            if (sq < best) {
                best = sq;
                pick = strafe;
            }
        }
        if (pick == 2) return;
        e.forward = -1;
        e.strafe = pick;
    };
}
