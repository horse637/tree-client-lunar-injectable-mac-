package me.horse.port.mc;

import me.horse.port.Engine;
import me.horse.port.event.CancellablePlayerUpdateEvent;
import me.horse.port.event.EventBus;
import me.horse.port.event.ItemSlowdownEvent;
import me.horse.port.event.MotionEvent;
import me.horse.port.event.MoveEvent;
import me.horse.port.event.MovementInputEvent;
import me.horse.port.event.PlayerUpdateTailEvent;
import me.horse.port.event.SprintEligibilityEvent;
import me.horse.port.event.SprintEvent;
import me.horse.port.game.player.InventoryStateTracker;
import me.horse.port.module.impl.combat.KnockbackDelayModule;
import me.horse.port.module.impl.exploit.phase.PhaseModule;
import me.horse.port.module.impl.exploit.phase.mode.PacketlessPhaseMode;
import me.horse.port.module.impl.exploit.phase.mode.VerticalPhaseMode;
import me.horse.port.module.impl.movement.SafeWalkModule;
import me.horse.port.module.impl.movement.inventorymove.InventoryMoveModule;
import me.horse.port.module.impl.player.autopotion.AutoPotionModule;
import me.horse.port.protocol.interaction.NativeInteractionHandler;
import me.horse.port.rotation.handler.RenderRotationTracker;
import me.horse.port.util.ScreenUtil;
import me.horse.port.util.Vec2f;
import me.horse.port.util.anticheat.ServerTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.client.C0BPacketEntityAction;
import net.minecraft.potion.Potion;
import net.minecraft.util.MovementInput;
import net.minecraft.util.Vec3;

// the engine's player tick logic, called from the player mixins
public final class PlayerPatch {
    private PlayerPatch() {}

    public static boolean on() {
        return Engine.INSTANCE != null;
    }

    // true = cancel the rest of onUpdate
    public static boolean preUpdate(EntityPlayerSP p) {
        CancellablePlayerUpdateEvent event = EventBus.post(new CancellablePlayerUpdateEvent());
        KnockbackDelayModule kd = KnockbackDelayModule.INSTANCE;
        if (!event.isCancelled() && kd != null && kd.isEnabled()) {
            synchronized (kd.lock) {
                if (kd.damageConsumed) {
                    kd.damageValidated = false;
                    kd.damageConsumed = false;
                }
            }
        }
        if (event.isCancelled()) return true;
        p.tree$previousTickPitch = p.tree$tickPitch;
        p.tree$tickPitch = p.rotationPitch;
        return false;
    }

    public static void ridingMotion(EntityPlayerSP p) {
        MotionEvent pre = new MotionEvent(p.posX, p.getEntityBoundingBox().minY, p.posZ, p.rotationYaw, p.rotationPitch, p.onGround, false, false, true);
        beginPre(p);
        EventBus.post(pre);
        applyPre();
        p.sendQueue.addToSendQueue(new C03PacketPlayer.C05PacketPlayerLook(pre.yaw, pre.pitch, pre.onGround));
        p.sendQueue.addToSendQueue(new net.minecraft.network.play.client.C0CPacketInput(p.moveStrafing, p.moveForward, p.movementInput.jump, p.movementInput.sneak));
        EventBus.post(new MotionEvent(pre.x, pre.y, pre.z, pre.yaw, pre.pitch, pre.onGround, pre.sprinting, pre.sneaking, false));
        applyPost();
    }

    public static void postUpdate(EntityPlayerSP p) {
        EventBus.post(new PlayerUpdateTailEvent());
    }

    public static void slotSpoofTail() {
        if (Engine.slotSpoofer != null && Engine.slotSpoofer.active && !InventoryStateTracker.isInServersideGui()) {
            if (Engine.slotSpoofer.field12 == Engine.slotSpoofer.field8) {
                ++Engine.slotSpoofer.field12;
            } else {
                Engine.slotSpoofer.field17 = false;
                Engine.slotSpoofer.active = false;
                Engine.slotSpoofer.field8 = 0;
                Engine.slotSpoofer.field12 = 0;
            }
        }
    }

    private static void beginPre(EntityPlayerSP p) {
        if (ServerTracker.INSTANCE != null) {
            ServerTracker.INSTANCE.field197 = ServerTracker.INSTANCE.field198;
            ServerTracker.INSTANCE.field198 = p.onGround;
        }
    }

    private static void applyPre() {
        if (Engine.inventoryStateTracker != null && (Engine.inventoryStateTracker.field16 < 3 || Engine.inventoryStateTracker.open)) {
            Engine.inventoryStateTracker.suppressSneak = true;
        }
    }

    private static void applyPost() {
        if (ServerTracker.INSTANCE != null) ServerTracker.INSTANCE.swung = true;
        if (Engine.inventoryStateTracker != null && !Engine.inventoryStateTracker.open) {
            ++Engine.inventoryStateTracker.field16;
        }
    }

    public static void walkingUpdate(EntityPlayerSP p) {
        MotionEvent pre = new MotionEvent(p.posX, p.getEntityBoundingBox().minY, p.posZ, p.rotationYaw, p.rotationPitch, p.onGround, p.isSprinting(), p.isSneaking(), true);
        beginPre(p);
        EventBus.post(pre);
        applyPre();

        if (pre.sprinting != p.serverSprintState) {
            p.sendQueue.addToSendQueue(new C0BPacketEntityAction(p, pre.sprinting ? C0BPacketEntityAction.Action.START_SPRINTING : C0BPacketEntityAction.Action.STOP_SPRINTING));
            p.serverSprintState = pre.sprinting;
        }
        if (pre.sneaking != p.serverSneakState) {
            p.sendQueue.addToSendQueue(new C0BPacketEntityAction(p, pre.sneaking ? C0BPacketEntityAction.Action.START_SNEAKING : C0BPacketEntityAction.Action.STOP_SNEAKING));
            p.serverSneakState = pre.sneaking;
        }

        if (Minecraft.getMinecraft().getRenderViewEntity() == p) {
            if (Mc.protocol.interactionHandler instanceof NativeInteractionHandler) {
                p.sendQueue.addToSendQueue(((NativeInteractionHandler) Mc.protocol.interactionHandler).createWalkingUpdatePacket(p, pre.onGround, pre.x, pre.y, pre.z, pre.yaw, pre.pitch));
            } else {
                double dx = pre.x - p.lastReportedPosX;
                double dy = pre.y - p.lastReportedPosY;
                double dz = pre.z - p.lastReportedPosZ;
                double dyaw = pre.yaw - p.lastReportedYaw;
                double dpitch = pre.pitch - p.lastReportedPitch;
                boolean moved = dx * dx + dy * dy + dz * dz > 9.0E-4D || p.positionUpdateTicks >= 20;
                boolean rotated = dyaw != 0.0D || dpitch != 0.0D;
                if (p.ridingEntity == null) {
                    if (moved && rotated) p.sendQueue.addToSendQueue(new C03PacketPlayer.C06PacketPlayerPosLook(pre.x, pre.y, pre.z, pre.yaw, pre.pitch, pre.onGround));
                    else if (moved) p.sendQueue.addToSendQueue(new C03PacketPlayer.C04PacketPlayerPosition(pre.x, pre.y, pre.z, pre.onGround));
                    else if (rotated) p.sendQueue.addToSendQueue(new C03PacketPlayer.C05PacketPlayerLook(pre.yaw, pre.pitch, pre.onGround));
                    else p.sendQueue.addToSendQueue(new C03PacketPlayer(pre.onGround));
                } else {
                    p.sendQueue.addToSendQueue(new C03PacketPlayer.C06PacketPlayerPosLook(p.motionX, -999.0D, p.motionZ, pre.yaw, pre.pitch, pre.onGround));
                    moved = false;
                }
                ++p.positionUpdateTicks;
                if (moved) {
                    p.lastReportedPosX = pre.x;
                    p.lastReportedPosY = pre.y;
                    p.lastReportedPosZ = pre.z;
                    p.positionUpdateTicks = 0;
                }
                if (rotated) {
                    p.lastReportedYaw = pre.yaw;
                    p.lastReportedPitch = pre.pitch;
                }
                p.tree$lastReportedOnGround = pre.onGround;
            }
        }

        EventBus.post(new MotionEvent(pre.x, pre.y, pre.z, pre.yaw, pre.pitch, pre.onGround, pre.sprinting, pre.sneaking, false));
        applyPost();
    }

    // --- onLivingUpdate pieces ---

    public static boolean prevJump, prevSneak, prevForward;
    private static boolean blockedByUse;
    private static float effectiveForward;

    public static void livingHead(EntityPlayerSP p) {
        prevJump = p.movementInput.jump;
        prevSneak = p.movementInput.sneak;
        prevForward = p.movementInput.moveForward >= 0.8F;
    }

    // replaces the vanilla "using item" slowdown; vanilla's own check is told false
    public static void slowdown(EntityPlayerSP p) {
        ItemSlowdownEvent slowdown = EventBus.post(new ItemSlowdownEvent(0.2F, p.isUsingItem()));
        if (slowdown.apply && !p.isRiding()) {
            p.movementInput.moveStrafe *= slowdown.factor;
            p.movementInput.moveForward *= slowdown.factor;
            p.sprintToggleTimer = 0;
        }
        float forward = p.movementInput.moveForward;
        if (slowdown.allowSprinting) {
            forward = slowdown.apply && slowdown.factor != 0.0F ? forward / slowdown.factor : forward;
            blockedByUse = false;
        } else {
            blockedByUse = slowdown.apply;
        }
        if (slowdown.ignoreSneakForSprint && p.movementInput.sneak) {
            forward = (float) (forward / 0.3D);
        }
        effectiveForward = forward;
    }

    public static boolean pushOutAllowed() {
        PhaseModule phase = PhaseModule.INSTANCE;
        return phase == null || !phase.isEnabled()
                || !(phase.mode.getValue() instanceof PacketlessPhaseMode || phase.mode.getValue() instanceof VerticalPhaseMode);
    }

    // the engine's sprint rules, vanilla's setSprinting calls in that block are skipped
    public static void sprint(EntityPlayerSP p) {
        Minecraft mc = Minecraft.getMinecraft();
        float f = 0.8F;
        boolean food = (float) p.getFoodStats().getFoodLevel() > 6.0F || p.capabilities.allowFlying;
        p.tree$omniSprint = false;
        SprintEligibilityEvent sprintEvent = EventBus.post(new SprintEligibilityEvent(food));
        boolean potionSprint = AutoPotionModule.INSTANCE != null && AutoPotionModule.INSTANCE.isEnabled()
                && AutoPotionModule.INSTANCE.plan != null && AutoPotionModule.INSTANCE.plan.sprinting;
        if (!potionSprint && InventoryMoveModule.INSTANCE != null && InventoryMoveModule.INSTANCE.isEnabled()
                && sprintEvent.sprintEligible && ScreenUtil.isSettingsScreenOpen()) {
            sprintEvent.sprintEligible = false;
        }
        boolean eligible = sprintEvent.sprintEligible;
        if (Math.abs(effectiveForward) < f && Math.abs(p.movementInput.moveStrafe) < f) {
            p.tree$omniSprint = false;
        }
        boolean blind = SprintEvent.isSprintAllowed() && p.isPotionActive(Potion.blindness);
        if (p.onGround && !prevSneak && !prevForward && (p.tree$omniSprint || effectiveForward >= f) && !p.isSprinting() && eligible && !blockedByUse && !blind) {
            if (p.sprintToggleTimer <= 0 && !mc.gameSettings.keyBindSprint.isKeyDown()) {
                p.sprintToggleTimer = 7;
            } else {
                p.setSprinting(true);
            }
        }
        if (!p.isSprinting() && (p.tree$omniSprint || effectiveForward >= f) && eligible && !blockedByUse && !blind && mc.gameSettings.keyBindSprint.isKeyDown()) {
            p.setSprinting(true);
        }
        if (p.isSprinting() && ((effectiveForward < f && !p.tree$omniSprint) || p.isCollidedHorizontally || !eligible)) {
            p.setSprinting(false);
        }
    }

    public static void armYaw(EntityPlayerSP p) {
        if (Minecraft.getMinecraft().getRenderViewEntity() != p) return;
        Minecraft mc = Minecraft.getMinecraft();
        Vec2f tracked = RenderRotationTracker.INSTANCE.rotation;
        if (mc.tree$cameraOverride == null && tracked == null) return;
        // vanilla already eased toward the real rotation, redo it toward the camera one
        p.renderArmPitch = p.prevRenderArmPitch;
        p.renderArmYaw = p.prevRenderArmYaw;
        float armPitch = mc.tree$cameraOverride != null ? mc.tree$cameraOverride.rotationPitch : tracked.y;
        float armYaw = mc.tree$cameraOverride != null ? mc.tree$cameraOverride.rotationYaw : tracked.x;
        p.renderArmPitch = (float) (p.renderArmPitch + (armPitch - p.renderArmPitch) * 0.5D);
        p.renderArmYaw = (float) (p.renderArmYaw + (armYaw - p.renderArmYaw) * 0.5D);
    }

    public static double attackSlowdown() {
        me.horse.port.event.AttackSlowdownEvent slowdown = EventBus.post(new me.horse.port.event.AttackSlowdownEvent());
        me.horse.port.module.impl.movement.sprint.SprintModule sprint = me.horse.port.module.impl.movement.sprint.SprintModule.INSTANCE;
        if (sprint != null && sprint.isEnabled() && sprint.isVelocitySprintResetActive()) slowdown.factor = 0.6D;
        return slowdown.factor;
    }

    public static double[] move(double x, double y, double z) {
        MoveEvent event = EventBus.post(new MoveEvent(x, y, z));
        if (ServerTracker.INSTANCE != null) ServerTracker.INSTANCE.field152 = new Vec3(event.x, event.y, event.z);
        return new double[] {event.x, event.y, event.z};
    }

    // --- movement input ---

    public static void movementInput(MovementInput in) {
        SafeWalkModule safe = SafeWalkModule.INSTANCE;
        if (safe != null && (safe.isEnabled() || safe.cooldown != null)) {
            safe.updateSneaking();
        }
        boolean sneakNow = in.sneak;
        float scale = sneakNow ? 0.3F : 1.0F;
        float forward = in.moveForward / scale;
        float strafe = in.moveStrafe / scale;
        MovementInputEvent event = new MovementInputEvent(forward > 0, forward < 0, strafe > 0, strafe < 0, in.jump, sneakNow);
        EventBus.post(event);
        float f = 0, s = 0;
        if (event.forward) ++f;
        if (event.back) --f;
        if (event.left) ++s;
        if (event.right) --s;
        // keep analog values from other mods when nothing changed
        if (event.forward == forward > 0 && event.back == forward < 0) f = forward;
        if (event.left == strafe > 0 && event.right == strafe < 0) s = strafe;
        in.jump = event.jump;
        in.sneak = event.sneak;
        if (in.sneak) {
            f = (float) (f * event.sneakMultiplier);
            s = (float) (s * event.sneakMultiplier);
        }
        in.moveForward = f;
        in.moveStrafe = s;
    }
}
