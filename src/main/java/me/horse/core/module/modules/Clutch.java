package me.horse.core.module.modules;

import me.horse.core.event.EventTarget;
import me.horse.core.event.events.TickEvent;
import me.horse.core.event.events.UpdateEvent;
import me.horse.core.module.Module;
import me.horse.core.property.properties.BooleanProperty;
import me.horse.core.property.properties.FloatProperty;
import me.horse.core.property.properties.IntProperty;
import me.horse.core.property.properties.ModeProperty;
import me.horse.core.util.BlockSelect;
import me.horse.core.util.ItemUtil;
import me.horse.core.util.KeyUtil;
import me.horse.core.util.RotationUtil;
import me.horse.util.Drift;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.network.play.client.C0APacketAnimation;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import org.lwjgl.input.Mouse;

import java.util.concurrent.ThreadLocalRandom;

// turns onto the nearest placeable face while you fall and places, then eases the rotation back to your camera
public class Clutch extends Module {
    private static final Minecraft mc = Minecraft.getMinecraft();
    private static final double MAX_REACH_SQ = 4.49 * 4.49;

    // offsets around the block under you, nearest shell first (no upward ones)
    private static final int[] SHELL_ENDS = {1, 6, 19, 43, 79, 123, 163, 167};
    private static final int[] OFFSETS = {
        0x888, 0x887, 0x878, 0x788, 0x988, 0x889, 0x886, 0x877, 0x787, 0x987, 0x868, 0x778, 0x978, 0x688, 0xa88, 0x879,
        0x789, 0x989, 0x88a, 0x885, 0x876, 0x786, 0x986, 0x867, 0x777, 0x977, 0x687, 0xa87, 0x768, 0x968, 0x678, 0xa78,
        0x588, 0xb88, 0x869, 0x779, 0x979, 0x689, 0xa89, 0x87a, 0x78a, 0x98a, 0x88b, 0x884, 0x875, 0x785, 0x985, 0x866,
        0x776, 0x976, 0x686, 0xa86, 0x767, 0x967, 0x677, 0xa77, 0x587, 0xb87, 0x668, 0xa68, 0x578, 0xb78, 0x488, 0xc88,
        0x769, 0x969, 0x679, 0xa79, 0x589, 0xb89, 0x86a, 0x77a, 0x97a, 0x68a, 0xa8a, 0x87b, 0x78b, 0x98b, 0x88c, 0x874,
        0x784, 0x984, 0x865, 0x775, 0x975, 0x685, 0xa85, 0x766, 0x966, 0x676, 0xa76, 0x586, 0xb86, 0x667, 0xa67, 0x577,
        0xb77, 0x487, 0xc87, 0x568, 0xb68, 0x478, 0xc78, 0x669, 0xa69, 0x579, 0xb79, 0x489, 0xc89, 0x76a, 0x96a, 0x67a,
        0xa7a, 0x58a, 0xb8a, 0x86b, 0x77b, 0x97b, 0x68b, 0xa8b, 0x87c, 0x78c, 0x98c, 0x774, 0x974, 0x684, 0xa84, 0x765,
        0x965, 0x675, 0xa75, 0x585, 0xb85, 0x666, 0xa66, 0x576, 0xb76, 0x486, 0xc86, 0x567, 0xb67, 0x477, 0xc77, 0x569,
        0xb69, 0x479, 0xc79, 0x66a, 0xa6a, 0x57a, 0xb7a, 0x48a, 0xc8a, 0x76b, 0x96b, 0x67b, 0xa7b, 0x58b, 0xb8b, 0x77c,
        0x97c, 0x68c, 0xa8c, 0x575, 0xb75, 0x57b, 0xb7b,
    };

    public final IntProperty range = new IntProperty("range", 7, 1, 7);
    public final IntProperty fov = new IntProperty("fov", 360, 50, 360);
    public final IntProperty minimumHeight = new IntProperty("minimum-height", 4, 1, 10);
    public final FloatProperty clickSpeed = new FloatProperty("click-speed", 20.0F, 10.0F, 20.0F);
    public final IntProperty randomization = new IntProperty("randomization", 15, 0, 100);
    public final ModeProperty selectBlocks = new ModeProperty("select-blocks", 1, BlockSelect.MODES);
    public final BooleanProperty onlyPlaceSideways = new BooleanProperty("only-place-sideways", false);
    public final IntProperty baseSpeed = new IntProperty("base-speed", 3600, 400, 3600);
    public final FloatProperty acceleration = new FloatProperty("acceleration", 1.0F, 0.3F, 1.0F);
    public final IntProperty accelerationStrength = new IntProperty("acceleration-strength", 100, 0, 100);
    public final BooleanProperty multipoint = new BooleanProperty("multipoint", false);
    public final IntProperty delay = new IntProperty("delay", 50, 50, 500);
    public final IntProperty duration = new IntProperty("duration", 50, 50, 500);
    public final BooleanProperty keepJumpDirection = new BooleanProperty("keep-jump-direction", false);
    public final BooleanProperty disableAfterwards = new BooleanProperty("disable-afterwards", false);
    public final BooleanProperty swapBack = new BooleanProperty("swap-back", true);
    public final BooleanProperty hold = new BooleanProperty("hold", false);
    public final BooleanProperty inAir = new BooleanProperty("in-air", true);
    public final BooleanProperty damaged = new BooleanProperty("damaged", true);
    public final BooleanProperty movingBackwards = new BooleanProperty("moving-backwards", false);

    private float clickCooldown;
    private boolean clutching;
    private BlockPos target = BlockPos.ORIGIN;
    private boolean topFace;
    private boolean spoofing;
    private boolean wasSpoofing;
    private float spoofYaw;
    private float spoofPitch;
    private int sinceDamage;
    private int jumpWindow;
    private int delayTicks;
    private int durationTicks;
    private boolean pendingDisable;
    private int slotBefore = -1;
    private Vec3 aimPoint = new Vec3(0, 0, 0);
    private double jumpYawAccum;
    private final Drift verticalYawDrift = new Drift();
    private final Drift yawSpeedDrift = new Drift();
    private final Drift pitchSpeedDrift = new Drift();
    private final Drift yawMultDrift = new Drift();
    private final Drift pitchMultDrift = new Drift();
    private final Drift topXDrift = new Drift();
    private final Drift topZDrift = new Drift();
    private final Drift insetDrift = new Drift();
    private final Drift sideXDrift = new Drift();
    private final Drift sideZDrift = new Drift();

    public Clutch() {
        super("Clutch", false, 0);
    }

    private float rand() {
        return this.randomization.getValue() / 100.0F;
    }

    private boolean focused() {
        return mc.thePlayer != null && mc.theWorld != null && mc.inGameHasFocus && mc.currentScreen == null;
    }

    private static boolean solid(int x, int y, int z) {
        return Block.getIdFromBlock(mc.theWorld.getBlockState(new BlockPos(x, y, z)).getBlock()) != 0;
    }

    private static float[] rotationTo(Vec3 from, Vec3 to) {
        double dx = to.xCoord - from.xCoord;
        double dy = to.yCoord - from.yCoord;
        double dz = to.zCoord - from.zCoord;
        double dist = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) (Math.atan2(dz, dx) * 180.0 / Math.PI) - 90.0F;
        float pitch = (float) -(Math.atan2(dy, dist) * 180.0 / Math.PI);
        return new float[]{yaw, pitch};
    }

    private static float clamp(float min, float max, float v) {
        return v < min ? min : (v > max ? max : v);
    }

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    private static float range(float min, float max) {
        return min + ThreadLocalRandom.current().nextFloat() * (max - min);
    }

    private float[] current() {
        return this.wasSpoofing ? new float[]{this.spoofYaw, this.spoofPitch} : new float[]{mc.thePlayer.rotationYaw, mc.thePlayer.rotationPitch};
    }

    private void turn(float dyaw, float dpitch) {
        float[] cur = this.current();
        this.spoofYaw = cur[0] + dyaw;
        this.spoofPitch = MathHelper.clamp_float(cur[1] + dpitch, -90.0F, 90.0F);
        this.wasSpoofing = true;
    }

    // humanized point on the side face of a candidate block plus how far we'd have to turn to it
    private float sideAim(Vec3 eyes, float[] cur, Vec3 anchor, BlockPos base, int dx, int dy, int dz, Vec3[] out) {
        float r = this.rand();
        float insetNoise = (float) this.insetDrift.sample(0.0, 0.05, 1.0);
        double offX = this.sideXDrift.sample(-0.01, 0.01, 0.5) * r;
        double offZ = this.sideZDrift.sample(-0.01, 0.01, 0.5) * r;

        if (!this.multipoint.getValue()) {
            double fracX = Math.abs(anchor.xCoord % 1.0);
            double fracZ = Math.abs(anchor.zCoord % 1.0);
            double gridX = fracX > 0.5 ? Math.abs(fracX - 1.0) : fracX;
            double gridZ = fracZ > 0.5 ? Math.abs(fracZ - 1.0) : fracZ;
            offX += (this.aimPoint.xCoord < anchor.xCoord ? -1.0 : 1.0) * gridX;
            offZ += (this.aimPoint.zCoord < anchor.zCoord ? -1.0 : 1.0) * gridZ;
        }

        double faceX = dx < 0 ? 1.0 : 0.0;
        double faceZ = dz < 0 ? 1.0 : 0.0;
        double inset = r * insetNoise + 0.1;
        double minX = inset, maxX = 1.0 - inset, minZ = faceZ, maxZ = faceZ;
        if (Math.abs(dx) > Math.abs(dz)) {
            minX = maxX = faceX;
            minZ = inset;
            maxZ = 1.0 - inset;
        }

        int bx = base.getX() + dx, by = base.getY() + dy, bz = base.getZ() + dz;
        double horiz = Math.abs(dx) + Math.abs(dz);
        double ax = clamp((float) (bx + minX), (float) (bx + maxX), (float) (anchor.xCoord + offX));
        double ay = by + 0.25 + clamp(0.0F, 0.65F, (float) (horiz * 0.25));
        double az = clamp((float) (bz + minZ), (float) (bz + maxZ), (float) (anchor.zCoord + offZ));

        Vec3 point = new Vec3(ax, ay, az);
        float[] want = rotationTo(eyes, point);
        out[0] = point;
        return Math.abs(MathHelper.wrapAngleTo180_float(want[0] - cur[0])) + Math.abs(want[1] - cur[1]);
    }

    // clicks whenever the sent look lands on the chosen face
    @EventTarget
    public void onTick(TickEvent event) {
        if (!this.isEnabled()) return;
        if (this.clickCooldown > 0.0F) {
            this.clickCooldown -= 1.0F;
            if (this.clickCooldown > 0.0F) return;
        }
        this.clickCooldown += 20.0F / this.clickSpeed.getValue();

        if (!this.focused() || !this.clutching || !this.wasSpoofing) return;
        MovingObjectPosition hit = RotationUtil.rayTraceBlocks(this.spoofYaw, this.spoofPitch, mc.playerController.getBlockReachDistance(), 1.0F);
        if (hit == null || hit.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK || !hit.getBlockPos().equals(this.target)) return;
        boolean side = hit.sideHit != EnumFacing.UP;
        if (this.topFace == side) return;
        if (!ItemUtil.isHoldingPlaceableBlock()) return;
        if (mc.playerController.onPlayerRightClick(mc.thePlayer, mc.theWorld, mc.thePlayer.getHeldItem(), hit.getBlockPos(), hit.sideHit, hit.hitVec)) {
            mc.thePlayer.swingItem();
        } else {
            mc.thePlayer.sendQueue.addToSendQueue(new C0APacketAnimation());
        }
        this.target = hit.getBlockPos().offset(hit.sideHit);
    }

    @EventTarget(priority = -100)
    public void onUpdate(UpdateEvent event) {
        if (!this.isEnabled()) return;
        this.clutching = false;
        this.spoofing = false;
        this.update();
        if (this.spoofing) {
            event.setRotation(this.spoofYaw, this.spoofPitch, 7);
            event.setMoveYaw(this.spoofYaw, 7);
        } else {
            this.wasSpoofing = false;
        }
    }

    private void update() {
        if (!this.focused()) {
            this.restoreSlot();
            return;
        }
        boolean onGround = mc.thePlayer.onGround;
        this.sinceDamage = mc.thePlayer.hurtTime == 0 ? this.sinceDamage + 1 : 0;

        // jumping right after a clutch snaps the sent look back so the jump goes where you face
        if (this.jumpWindow > 0) {
            this.jumpWindow--;
            if (onGround && this.wasSpoofing && this.keepJumpDirection.getValue() && KeyUtil.physicallyDown(mc.gameSettings.keyBindJump)) {
                float[] cur = this.current();
                double sign = this.jumpYawAccum < 0.0 ? 1.0 : -1.0;
                float jy = (float) (range(5.0F, 15.0F) * sign);
                float jp = (float) (range(5.0F, 15.0F) * sign);
                this.jumpYawAccum += jy;
                float r = this.rand();
                this.turn(MathHelper.wrapAngleTo180_float(mc.thePlayer.rotationYaw + jy * r - cur[0]), mc.thePlayer.rotationPitch + jp * r - cur[1]);
                this.spoofing = true;
                this.delayTicks = this.delay.getValue() / 50;
                return;
            }
        }

        if ((onGround && this.inAir.getValue())
            || (this.sinceDamage >= 11 && this.damaged.getValue())
            || mc.thePlayer.ridingEntity != null
            || (this.hold.getValue() && !Mouse.isButtonDown(1))) {
            this.inactive();
            return;
        }

        if (this.movingBackwards.getValue()) {
            double mx = mc.thePlayer.motionX, mz = mc.thePlayer.motionZ;
            double speed = Math.hypot(mx, mz);
            if (speed == 0.0) {
                this.inactive();
                return;
            }
            float back = (float) (mc.thePlayer.rotationYaw * -Math.PI / 180.0 - Math.PI);
            double cos = (MathHelper.sin(back) * mx + MathHelper.cos(back) * mz) / speed;
            if (Math.acos(Math.max(-1.0, Math.min(1.0, cos))) >= Math.PI * 0.5) {
                this.inactive();
                return;
            }
        }

        this.topFace = false;
        AxisAlignedBB box = mc.thePlayer.getEntityBoundingBox();
        double cx = (box.minX + box.maxX) * 0.5;
        double ay = box.minY - 0.99;
        double cz = (box.minZ + box.maxZ) * 0.5;
        Vec3 anchor = new Vec3(cx, ay, cz);
        int baseX = MathHelper.floor_double(cx), baseY = MathHelper.floor_double(ay), baseZ = MathHelper.floor_double(cz);
        BlockPos base = new BlockPos(baseX, baseY, baseZ);

        for (int i = 0; i < this.minimumHeight.getValue(); i++) {
            if (solid(baseX, baseY - i, baseZ)) {
                this.inactive();
                return;
            }
        }

        Vec3 eyes = mc.thePlayer.getPositionEyes(1.0F);
        float[] cur = this.current();
        int maxEntries = SHELL_ENDS[this.range.getValue()];
        long prevLimit = -3;
        float bestDist = Float.MAX_VALUE;
        Vec3 bestAim = null;
        BlockPos bestBlock = null;
        Vec3[] out = new Vec3[1];

        // keep the block we were already going for if it's still in view and reachable
        if (this.target.getY() <= ay && solid(this.target.getX(), this.target.getY(), this.target.getZ())) {
            float dist = this.sideAim(eyes, cur, anchor, base,
                this.target.getX() - baseX, this.target.getY() - baseY, this.target.getZ() - baseZ, out);
            if (dist <= this.fov.getValue() && eyes.squareDistanceTo(out[0]) < MAX_REACH_SQ) {
                MovingObjectPosition ray = mc.theWorld.rayTraceBlocks(eyes, out[0], false, true, false);
                BlockPos rayBlock = this.target;
                boolean clear = true;
                if (ray != null && ray.getBlockPos() != null) {
                    rayBlock = ray.getBlockPos();
                    clear = rayBlock.equals(this.target);
                }
                if (clear) {
                    bestAim = out[0];
                    bestBlock = rayBlock;
                    int manhattan = Math.abs(baseX - rayBlock.getX()) + Math.abs(baseY - rayBlock.getY()) + Math.abs(baseZ - rayBlock.getZ());
                    prevLimit = manhattan - 2;
                    bestDist = dist;
                }
            }
        }

        boolean below = false;
        for (int i = 0; i < maxEntries; i++) {
            int packed = OFFSETS[i];
            int dx = (packed & 0xF) - 8;
            int dy = ((packed >> 4) & 0xF) - 8;
            int dz = ((packed >> 8) & 0xF) - 8;
            int bx = baseX + dx, by = baseY + dy, bz = baseZ + dz;
            if (!solid(bx, by, bz)) continue;

            if (dx == 0 && dz == 0) {
                if (this.onlyPlaceSideways.getValue()) {
                    this.inactive();
                    return;
                }
                float r = this.rand();
                double inset = this.insetDrift.sample(0.0, 0.05, 1.0) * r + 0.1;
                double jx = this.topXDrift.sample(-0.1, 0.1, 1.0) * r;
                double jz = this.topZDrift.sample(-0.1, 0.1, 1.0) * r;
                double ax = clamp((float) (bx + inset), (float) (bx + 1 - inset), (float) (cx + jx));
                double az = clamp((float) (bz + inset), (float) (bz + 1 - inset), (float) (cz + jz));
                // aims far down so the look ends up nearly straight under you
                this.aimPoint = new Vec3(ax, Math.min(1.0, by + 1.0), az);
                this.target = new BlockPos(bx, by, bz);
                this.topFace = true;
                below = true;
                break;
            }

            int manhattan = Math.abs(dx) + Math.abs(dy) + Math.abs(dz);
            maxEntries = SHELL_ENDS[manhattan];
            float dist = this.sideAim(eyes, cur, anchor, base, dx, dy, dz, out);
            if ((dist <= bestDist || prevLimit > manhattan) && eyes.squareDistanceTo(out[0]) < MAX_REACH_SQ) {
                bestAim = out[0];
                bestBlock = new BlockPos(bx, by, bz);
                bestDist = dist;
            }
        }

        if (!below) {
            if (bestDist > this.fov.getValue() || bestAim == null) {
                this.inactive();
                return;
            }
            this.aimPoint = bestAim;
            this.target = bestBlock;
        }

        int mode = this.selectBlocks.getValue();
        if (mode != 0) {
            if (this.slotBefore < 0) this.slotBefore = mc.thePlayer.inventory.currentItem;
            BlockSelect.select(mode);
        }

        this.clutching = ItemUtil.isHoldingPlaceableBlock();
        if (!this.clutching) {
            this.inactive();
            return;
        }

        float maxDelay = this.rand() * 0.5F + 1.0F;
        this.delayTicks = (int) (range(1.0F, maxDelay) * (this.delay.getValue() / 50));
        this.jumpWindow = 10;
        this.pendingDisable = this.disableAfterwards.getValue();
        this.aim(eyes);
    }

    private void inactive() {
        this.clutching = false;
        if (this.delayTicks > 0) {
            this.delayTicks--;
            this.durationTicks = this.duration.getValue() / 50;
        } else if (this.durationTicks > 0) {
            this.durationTicks--;
        } else {
            this.restoreSlot();
            if (this.pendingDisable) {
                this.pendingDisable = false;
                this.setEnabled(false);
            }
            return;
        }
        this.aim(mc.thePlayer.getPositionEyes(1.0F));
    }

    private void aim(Vec3 eyes) {
        this.spoofing = true;
        float[] cur = this.current();

        if (this.clutching) {
            // already looking at the side of the target, hold still
            Vec3 look = ((me.horse.mixin.IAccessorEntity) mc.thePlayer).tree$callGetVectorForRotation(cur[1], cur[0]);
            Vec3 end = eyes.addVector(look.xCoord * 4.4, look.yCoord * 4.4, look.zCoord * 4.4);
            AxisAlignedBB inset = new AxisAlignedBB(
                this.target.getX() + 0.02, this.target.getY() + 0.02, this.target.getZ() + 0.02,
                this.target.getX() + 0.98, this.target.getY() + 1, this.target.getZ() + 0.98);
            MovingObjectPosition hit = inset.calculateIntercept(eyes, end);
            if (hit != null && hit.hitVec.yCoord < this.target.getY() + 0.99) {
                this.turn(0.0F, 0.0F);
                return;
            }

            float r = this.rand();
            float[] want = rotationTo(eyes, this.aimPoint);
            float dp = want[1] - cur[1];
            float dyaw = want[1] <= 89.999F
                ? MathHelper.wrapAngleTo180_float(want[0] - cur[0])
                : (float) this.verticalYawDrift.sample(-20.0, 20.0, 0.5) * r;

            float perTick = this.baseSpeed.getValue() / 20.0F;
            float minScale = r * -0.25F + 1.0F;
            float maxYaw = (float) this.yawSpeedDrift.sample(minScale, 1.0, 0.1) * perTick;
            float maxPitch = (float) this.pitchSpeedDrift.sample(minScale, 1.0, 0.1) * perTick;
            float clampedYaw = clamp(-maxYaw, maxYaw, dyaw);
            float clampedPitch = clamp(-maxPitch, maxPitch, dp);
            float accel = this.acceleration.getValue();
            float yawMult = accel + (float) this.yawMultDrift.sample(-0.05, 0.05, 0.1);
            float pitchMult = accel + (float) this.pitchMultDrift.sample(-0.05, 0.05, 0.1);
            float strength = this.accelerationStrength.getValue() / 100.0F;
            this.turn(lerp(clampedYaw, yawMult * dyaw, strength), lerp(clampedPitch, pitchMult * dp, strength));
        } else if (this.delayTicks <= 0 && this.durationTicks > 0 && this.wasSpoofing) {
            float dyaw = MathHelper.wrapAngleTo180_float(mc.thePlayer.rotationYaw - cur[0]);
            float dp = mc.thePlayer.rotationPitch - cur[1];
            this.turn(dyaw / this.durationTicks, dp / this.durationTicks);
        } else {
            this.turn(0.0F, 0.0F);
        }
    }

    private void restoreSlot() {
        if (this.slotBefore >= 0 && this.swapBack.getValue() && mc.thePlayer != null) {
            mc.thePlayer.inventory.currentItem = this.slotBefore;
        }
        this.slotBefore = -1;
    }

    @Override
    public void onEnabled() {
        this.wasSpoofing = false;
        this.clutching = false;
        this.delayTicks = this.durationTicks = this.jumpWindow = 0;
        this.sinceDamage = 100;
        this.slotBefore = -1;
        this.target = BlockPos.ORIGIN;
    }

    @Override
    public void onDisabled() {
        this.restoreSlot();
        this.wasSpoofing = false;
        this.clutching = false;
    }

    @Override
    public String[] suffix() {
        return new String[]{this.clutching ? "Placing" : "Idle"};
    }
}
