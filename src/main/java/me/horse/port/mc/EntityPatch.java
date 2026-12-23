package me.horse.port.mc;

import me.horse.port.module.impl.movement.SafeWalkModule;
import net.minecraft.client.Minecraft;
import net.minecraft.util.AxisAlignedBB;
import me.horse.port.event.EventBus;
import me.horse.port.event.JumpEligibilityEvent;
import me.horse.port.event.JumpEvent;
import me.horse.port.event.JumpMotionEvent;
import me.horse.port.event.MoveFlyingEvent;
import me.horse.port.event.StepHeightEvent;
import me.horse.port.event.WebMovementEvent;
import me.horse.port.module.impl.combat.targetstrafe.TargetStrafeModule;
import me.horse.port.module.impl.movement.DoubleJumpModule;
import me.horse.port.module.impl.movement.MovementFixModule;
import me.horse.port.module.impl.movement.NoJumpDelayModule;
import me.horse.port.module.impl.movement.scaffold.RewoundScaffoldMode;
import me.horse.port.module.impl.movement.scaffold.ScaffoldSettings;
import me.horse.port.module.impl.movement.scaffold.SprintScaffoldModule;
import me.horse.port.rotation.handler.RenderRotationTracker;
import me.horse.port.rotation.handler.RotationHandler;
import me.horse.port.util.MovementUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.Potion;
import net.minecraft.util.MathHelper;

// the engine's entity movement logic, called from the entity mixins
public final class EntityPatch {
    private EntityPatch() {}

    private static boolean useCameraYaw() {
        return RotationHandler.INSTANCE.active
                && (MovementFixModule.INSTANCE == null || !MovementFixModule.INSTANCE.isEnabled())
                && !SprintScaffoldModule.active()
                && !RenderRotationTracker.INSTANCE.disabled
                && RenderRotationTracker.INSTANCE.rotation != null;
    }

    private static void endTower() {
        RewoundScaffoldMode r = RewoundScaffoldMode.INSTANCE;
        if (r != null && r.module != null && r.isActive() && r.towering && !r.shouldTower()) {
            r.towering = false;
        }
    }

    public static void moveFlying(Entity e, float strafe, float forward, float friction) {
        float yaw = e.rotationYaw;
        if (useCameraYaw()) yaw = RenderRotationTracker.INSTANCE.rotation.x;
        TargetStrafeModule ts = TargetStrafeModule.INSTANCE;
        if (ts != null && ts.isEnabled() && ts.strafeState != null) yaw = ts.strafeState.movementYaw;

        MoveFlyingEvent event = EventBus.post(new MoveFlyingEvent(true, friction, yaw));
        if (event.isCancelled()) {
            endTower();
            return;
        }
        friction = event.friction;
        yaw = event.rotationYaw;
        if (event.specialInputScaling) {
            strafe *= 100.0F;
            forward *= 100.0F;
        }
        float f = strafe * strafe + forward * forward;
        if (f >= 1.0E-4F) {
            f = MathHelper.sqrt_float(f);
            if (f < 1.0F) f = 1.0F;
            f = friction / f;
            strafe *= f;
            forward *= f;
            float sin = MathHelper.sin(yaw * (float) Math.PI / 180.0F);
            float cos = MathHelper.cos(yaw * (float) Math.PI / 180.0F);
            e.motionX += strafe * cos - forward * sin;
            e.motionZ += forward * cos + strafe * sin;
        }
        EventBus.post(new MoveFlyingEvent(false, friction, yaw));
        endTower();
    }

    public static void jump(EntityLivingBase e) {
        boolean sprintImpulse = e.isSprinting();
        float jumpYaw = e.rotationYaw;
        if (useCameraYaw()) jumpYaw = RenderRotationTracker.INSTANCE.rotation.x;

        JumpMotionEvent pre = new JumpMotionEvent(jumpYaw, sprintImpulse, true);
        TargetStrafeModule ts = TargetStrafeModule.INSTANCE;
        if (ts != null && ts.isEnabled() && ts.strafeState != null) pre.yaw = ts.strafeState.movementYaw;
        if (DoubleJumpModule.INSTANCE != null && DoubleJumpModule.INSTANCE.isEnabled()) DoubleJumpModule.INSTANCE.onJump(new JumpEvent());
        if (ScaffoldSettings.NCP != null && ScaffoldSettings.NCP.isActive()) pre.sprintImpulse = false;
        EventBus.post(pre);
        jumpYaw = pre.yaw;
        sprintImpulse = pre.sprintImpulse;

        e.motionY = jumpUpwardsMotion(e);
        if (e.isPotionActive(Potion.jump)) {
            e.motionY += (float) (e.getActivePotionEffect(Potion.jump).getAmplifier() + 1) * 0.1F;
        }
        if (sprintImpulse) {
            float f = jumpYaw * 0.017453292F;
            e.motionX -= MathHelper.sin(f) * 0.2F;
            e.motionZ += MathHelper.cos(f) * 0.2F;
        }
        e.isAirBorne = true;

        JumpMotionEvent post = new JumpMotionEvent(jumpYaw, sprintImpulse, false);
        if (DoubleJumpModule.INSTANCE != null && DoubleJumpModule.INSTANCE.isEnabled()) DoubleJumpModule.INSTANCE.onJump(new JumpEvent());
        if (ScaffoldSettings.NCP != null && ScaffoldSettings.NCP.isActive()) post.sprintImpulse = false;
        EventBus.post(post);
    }

    private static float jumpUpwardsMotion(EntityLivingBase e) {
        if (ScaffoldSettings.HYPIXEL != null && ScaffoldSettings.HYPIXEL.isActive()
                && ScaffoldSettings.HYPIXEL.module.settings.isTower() && ScaffoldSettings.HYPIXEL.module.settings.isTowerKeyDown()
                && !ScaffoldSettings.HYPIXEL.module.noAscendActive && !MovementUtil.isMoving() && MovementUtil.getSpeed() < 0.035D) {
            return 0.38F;
        }
        return e.getJumpUpwardsMotion();
    }

    // jump gate: returns {jumpTicks, onGround} the vanilla check should see
    public static boolean canJump(EntityLivingBase e) {
        JumpEligibilityEvent event = EventBus.post(new JumpEligibilityEvent(e.jumpTicks, e.onGround));
        NoJumpDelayModule njd = NoJumpDelayModule.INSTANCE;
        if (njd != null && njd.shouldRemoveDelay()) event.jumpTicks = 0;
        return event.onGround && event.jumpTicks < 1 && !JumpEvent.isJumpCancelled() && !MovementUtil.isAutoJumping();
    }

    public static double[] web(double x, double y, double z) {
        WebMovementEvent event = EventBus.post(new WebMovementEvent(x, y, z, 0.25D, 0.05000000074505806D));
        if (event.overrideMovement) return new double[] {event.x, event.y, event.z};
        return new double[] {x * event.horizontalDamping, y * event.verticalDamping, z * event.horizontalDamping};
    }

    public static boolean safeWalk(boolean sneakEdge) {
        return EventBus.post(new me.horse.port.event.SafeWalkEvent(sneakEdge)).safeWalk;
    }

    public static boolean hideSneak() {
        SafeWalkModule safe = SafeWalkModule.INSTANCE;
        return safe != null && safe.shouldHideSneakAnimation();
    }

    // eye height the camera should use, or 0 to leave it alone
    public static float cameraEyeHeight(Entity e) {
        SafeWalkModule safe = SafeWalkModule.INSTANCE;
        boolean hide = e == Minecraft.getMinecraft().thePlayer && e.isSneaking() && !((EntityLivingBase) e).isPlayerSleeping()
                && safe != null && (safe.isEnabled() || safe.cooldown != null) && safe.shouldHideSneakAnimation();
        return hide ? 1.62F : 0.0F;
    }

    public static float step(Entity e, AxisAlignedBB start, double x, double z) {
        StepHeightEvent event = EventBus.post(new StepHeightEvent(e.stepHeight));
        if (event.enabled || event.stepHeight <= 0.0F) return event.stepHeight;
        return Mc.collidingBoxes(e.worldObj, e, start.addCoord(x, event.stepHeight, z), true, true).isEmpty() ? 0.0F : event.stepHeight;
    }
}
