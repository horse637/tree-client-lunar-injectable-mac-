package me.horse.module.impl.player;

import me.horse.event.Listener;
import me.horse.event.Subscribe;
import me.horse.event.impl.MotionEvent;
import me.horse.event.impl.UpdateEvent;
import me.horse.module.Category;
import me.horse.module.Module;
import me.horse.module.ModuleInfo;
import me.horse.setting.BooleanSetting;
import me.horse.setting.ModeSetting;
import me.horse.setting.NumberSetting;
import me.horse.util.Drift;
import me.horse.util.InvUtil;
import me.horse.util.PlaceUtil;
import me.horse.util.RotationUtil;
import me.horse.util.Rotations;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import org.lwjgl.input.Mouse;

// silently turns onto a block and places under you when you're about to fall, then eases back to your view
@ModuleInfo(name = "Clutch", description = "Saves you when falling or knocked off", category = Category.PLAYER)
public final class Clutch extends Module {
    private final NumberSetting range = register(new NumberSetting("Range", 7, 3, 8, 0.1));
    private final NumberSetting fov = register(new NumberSetting("FOV", 360, 30, 360, 5).unit("\u00b0"));
    private final NumberSetting minimumHeight = register(new NumberSetting("Minimum height", 4, 0, 20, 0.5));
    private final NumberSetting clickSpeed = register(new NumberSetting("Click speed", 20, 1, 20, 1).unit(" cps"));
    private final NumberSetting randomization = register(new NumberSetting("Randomization", 15, 0, 50, 1).unit("%"));
    private final ModeSetting selectBlocks = register(new ModeSetting("Select blocks", "On depletion", "Never", "Always", "On depletion"));
    private final BooleanSetting onlySideways = register(new BooleanSetting("Only place sideways", false));
    private final NumberSetting baseSpeed = register(new NumberSetting("Base speed", 3600, 90, 7200, 30).unit("\u00b0/s"));
    private final NumberSetting acceleration = register(new NumberSetting("Acceleration", 1, 0, 5, 0.1));
    private final NumberSetting accelerationStrength = register(new NumberSetting("Acceleration strength", 100, 0, 200, 1).unit("%"));
    private final BooleanSetting multipoint = register(new BooleanSetting("Multipoint", false));
    private final NumberSetting delay = register(new NumberSetting("Delay", 50, 0, 500, 50).unit("ms"));
    private final NumberSetting duration = register(new NumberSetting("Duration", 50, 0, 1000, 50).unit("ms"));
    private final BooleanSetting keepJumpDirection = register(new BooleanSetting("Keep jump direction", false));
    private final BooleanSetting disableAfterwards = register(new BooleanSetting("Disable afterwards", false));
    private final BooleanSetting swapBack = register(new BooleanSetting("Swap back", true));
    private final BooleanSetting hold = register(new BooleanSetting("Hold", false));
    private final BooleanSetting inAir = register(new BooleanSetting("In air", true));
    private final BooleanSetting damaged = register(new BooleanSetting("Damaged", true));
    private final BooleanSetting movingBackwards = register(new BooleanSetting("Moving backwards", false));

    public Clutch() {
        group("Placing", range, fov, minimumHeight, clickSpeed, randomization, selectBlocks, onlySideways, multipoint);
        group("Rotation", baseSpeed, acceleration, accelerationStrength, delay, duration, keepJumpDirection);
        group("Triggers", hold, inAir, damaged, movingBackwards);
        group("After", disableAfterwards, swapBack);
    }

    private final Drift yawDrift = new Drift();
    private final Drift pitchDrift = new Drift();
    private final Drift wobble = new Drift();
    private boolean active;
    private boolean placedAny;
    private int sinceDamage = 100;
    private int clickCooldown;
    private int delayTicks;
    private int snapTicks;
    private int slotBefore = -1;
    private float[] rot;
    private PlaceUtil.Spot spot;
    private Vec3 aim;

    @Override
    protected void onDisable() {
        if (active) end();
        active = false;
        delayTicks = snapTicks = 0;
        rot = null;
    }

    // every block in the column under us down to min height has to be air
    private boolean highEnough() {
        int h = (int) minimumHeight.getDouble();
        for (int i = 1; i <= h; i++) {
            if (!mc.theWorld.isAirBlock(new BlockPos(mc.thePlayer.posX, mc.thePlayer.posY - i, mc.thePlayer.posZ))) return false;
        }
        return true;
    }

    private boolean goingBackwards() {
        double mx = mc.thePlayer.motionX, mz = mc.thePlayer.motionZ;
        double sp = Math.hypot(mx, mz);
        if (sp == 0) return false;
        double rad = Math.toRadians(mc.thePlayer.rotationYaw);
        double bx = Math.sin(rad), bz = -Math.cos(rad);
        return (bx * mx + bz * mz) / sp > 0;
    }

    private boolean triggered() {
        if (mc.thePlayer.capabilities.isFlying || mc.thePlayer.ridingEntity != null) return false;
        if (hold.isEnabled() && !Mouse.isButtonDown(1)) return false;
        if (inAir.isEnabled() && mc.thePlayer.onGround) return false;
        if (damaged.isEnabled() && sinceDamage >= 11) return false;
        if (movingBackwards.isEnabled() && !goingBackwards()) return false;
        return highEnough();
    }

    @Subscribe
    private final Listener<UpdateEvent> onUpdate = e -> {
        if (!e.isPre()) return;
        sinceDamage = mc.thePlayer.hurtTime == 0 ? sinceDamage + 1 : 0;
        float[] cam = {mc.thePlayer.rotationYaw, mc.thePlayer.rotationPitch};

        if (triggered()) {
            if (!active) {
                active = true;
                slotBefore = mc.thePlayer.inventory.currentItem;
                rot = Rotations.isActive() ? new float[]{Rotations.yaw(), Rotations.pitch()} : cam;
            }
            PlaceUtil.selectBlocks(selectBlocks.get());
            findSpot();
            delayTicks = (int) (delay.getDouble() / 50);
            snapTicks = (int) (duration.getDouble() / 50);
            if (aim != null) turn();
            Rotations.set(rot, true, 180);
            return;
        }
        if (active) end();
        if (rot == null) return;

        // jumping right after a clutch snaps straight back so the jump goes where you look
        if (keepJumpDirection.isEnabled() && mc.thePlayer.onGround && mc.gameSettings.keyBindJump.isKeyDown()) {
            delayTicks = snapTicks = 0;
        }
        if (delayTicks > 0) {
            delayTicks--;
        } else if (snapTicks > 0) {
            rot = new float[]{rot[0] + RotationUtil.yawDiff(cam[0], rot[0]) / snapTicks, rot[1] + (cam[1] - rot[1]) / snapTicks};
            snapTicks--;
        } else {
            rot = null;
            return;
        }
        Rotations.set(rot, true, 180);
    };

    private void turn() {
        float rand = randomization.getFloat() / 100;
        float[] want = RotationUtil.to(aim);
        float dy = RotationUtil.yawDiff(want[0], rot[0]);
        // straight down has no real yaw, wander a bit instead of locking it
        if (want[1] > 89.99f) dy = (float) wobble.sample(-20, 20, 0.5) * rand;
        float dp = want[1] - rot[1];
        float base = baseSpeed.getFloat() / 20;
        float maxYaw = (float) yawDrift.sample(1 - rand * 0.25, 1, 1) * base;
        float maxPitch = (float) pitchDrift.sample(1 - rand * 0.25, 1, 1) * base;
        float k = accelerationStrength.getFloat() / 100;
        float stepYaw = lerp(clamp(dy, maxYaw), acceleration.getFloat() * dy, k);
        float stepPitch = lerp(clamp(dp, maxPitch), acceleration.getFloat() * dp, k);
        rot = RotationUtil.fix(new float[]{rot[0] + stepYaw, Math.max(-90, Math.min(90, rot[1] + stepPitch))}, rot);
    }

    private static float clamp(float v, float max) {
        return Math.max(-max, Math.min(max, v));
    }

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    private void findSpot() {
        spot = null;
        aim = null;
        if (!InvUtil.holdingBlock()) return;
        double px = mc.thePlayer.posX + mc.thePlayer.motionX;
        double pz = mc.thePlayer.posZ + mc.thePlayer.motionZ;
        int feet = MathHelper.floor_double(mc.thePlayer.posY + mc.thePlayer.motionY);
        Vec3 eyes = RotationUtil.eyes();
        for (int dy = 1; dy <= 3 && spot == null; dy++) {
            PlaceUtil.Spot s = PlaceUtil.find(new BlockPos(px, feet - dy, pz), 2, onlySideways.isEnabled());
            if (s == null) continue;
            Vec3 point = multipoint.isEnabled() ? PlaceUtil.bestPoint(s, 5, rot, true) : PlaceUtil.faceCenter(s);
            if (point.distanceTo(eyes) > range.getDouble()) continue;
            float[] r = RotationUtil.to(eyes, point);
            float off = Math.abs(RotationUtil.yawDiff(r[0], rot[0])) + Math.abs(r[1] - rot[1]);
            if (off > fov.getDouble()) continue;
            spot = s;
            aim = point;
        }
    }

    // clicks on a fixed tick cadence, only when the server-side look actually lands on the face
    @Subscribe
    private final Listener<MotionEvent> onMotion = e -> {
        if (e.isPre() || !active) return;
        if (clickCooldown > 0 && --clickCooldown > 0) return;
        double r = randomization.getDouble() / 100;
        double cps = clickSpeed.getDouble() * (1 + (Math.random() * 2 - 1) * r);
        clickCooldown = Math.max(1, (int) Math.round(20 / Math.max(1, cps)));
        if (spot == null || !PlaceUtil.lands(spot, e.getYaw(), e.getPitch())) return;
        if (PlaceUtil.place(spot, PlaceUtil.ray(e.getYaw(), e.getPitch()).hitVec, false)) placedAny = true;
    };

    private void end() {
        if (swapBack.isEnabled() && slotBefore >= 0 && isInGame()) mc.thePlayer.inventory.currentItem = slotBefore;
        boolean saved = placedAny;
        active = false;
        placedAny = false;
        spot = null;
        aim = null;
        slotBefore = -1;
        if (saved && disableAfterwards.isEnabled() && isEnabled()) setEnabled(false);
    }
}
