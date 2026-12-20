package me.horse.core.module.modules;

import me.horse.core.Core;
import me.horse.core.enums.DelayModules;
import me.horse.core.event.EventTarget;
import me.horse.core.event.events.KnockbackEvent;
import me.horse.core.event.events.LoadWorldEvent;
import me.horse.core.event.events.MoveInputEvent;
import me.horse.core.event.events.PacketReceiveSyncEvent;
import me.horse.core.event.events.PostUpdateEvent;
import me.horse.core.event.events.ReceivePacketEvent;
import me.horse.core.module.Module;
import me.horse.core.property.properties.BooleanProperty;
import me.horse.core.property.properties.FloatProperty;
import me.horse.core.property.properties.ModeProperty;
import me.horse.core.property.properties.PercentProperty;
import me.horse.core.property.properties.TextProperty;
import me.horse.core.util.ItemUtil;
import me.horse.core.util.MoveUtil;
import me.horse.core.util.PlayerUtil;
import me.horse.core.util.RandomUtil;
import me.horse.core.util.RotationUtil;
import me.horse.core.util.TeamUtil;
import me.horse.mixin.IAccessorEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.network.play.server.S19PacketEntityStatus;
import net.minecraft.network.play.server.S27PacketExplosion;
import net.minecraft.potion.Potion;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;

public class Velocity extends Module {
    private static final Minecraft mc = Minecraft.getMinecraft();
    private boolean pendingExplosion = false;
    private boolean fakeKnockback = true;
    private boolean delaying = false;
    private int resetTicks = 0;
    private int forwardTicks = 0;
    private boolean sprintTap = false;
    private double kbX;
    private double kbZ;

    public final ModeProperty mode = new ModeProperty("mode", 2, new String[]{"Normal", "JumpReset", "HardReset"});
    public final PercentProperty horizontal = new PercentProperty("horizontal", 100, () -> this.mode.getValue() == 0);
    public final PercentProperty vertical = new PercentProperty("vertical", 100, () -> this.mode.getValue() == 0);
    public final FloatProperty resetChance = new FloatProperty("reset-chance", 100.0F, 0.0F, 100.0F, () -> this.mode.getValue() != 0);
    public final BooleanProperty delay = new BooleanProperty("delay", false);
    public final FloatProperty delayChance = new FloatProperty("delay-chance", 85.0F, 0.0F, 100.0F, this.delay::getValue);
    public final FloatProperty maximumDelay = new FloatProperty("maximum-delay", 150.0F, 50.0F, 1000.0F, this.delay::getValue);
    public final FloatProperty distanceToTarget = new FloatProperty("distance-to-target", 5.3F, 0.0F, 10.0F);
    public final BooleanProperty requireMouseDown = new BooleanProperty("require-mouse-down", false);
    public final BooleanProperty requireLeftMouse = new BooleanProperty("require-left-mouse", false);
    public final BooleanProperty requireMovingForward = new BooleanProperty("require-moving-forward", false);
    public final BooleanProperty requireAim = new BooleanProperty("require-aim", false);
    public final BooleanProperty lookingAtPlayer = new BooleanProperty("looking-at-player", false);
    public final BooleanProperty inAir = new BooleanProperty("in-air", false);
    public final BooleanProperty restrictHeldItem = new BooleanProperty("restrict-held-item", false);
    public final TextProperty whitelistedItems = new TextProperty("whitelisted-items", "", this.restrictHeldItem::getValue);
    public final BooleanProperty edgeSafety = new BooleanProperty("edge-safety", true);
    public final BooleanProperty directionCheck = new BooleanProperty("direction-check", false);
    public final BooleanProperty sprintResetSync = new BooleanProperty("sprint-reset-sync", false);
    public final BooleanProperty tickTiming = new BooleanProperty("tick-timing", true);
    public final PercentProperty explosionsHorizontal = new PercentProperty("explosions-horizontal", 100);
    public final PercentProperty explosionsVertical = new PercentProperty("explosions-vertical", 100);

    public Velocity() {
        super("Velocity", false, 0);
    }

    private boolean isInLiquidOrWeb() {
        return mc.thePlayer.isInWater() || mc.thePlayer.isInLava() || ((IAccessorEntity) mc.thePlayer).tree$getIsInWeb();
    }

    private EntityPlayer nearestEnemy() {
        EntityPlayer best = null;
        double bestDistance = this.distanceToTarget.getValue();
        for (EntityPlayer player : mc.theWorld.playerEntities) {
            if (player == mc.thePlayer || player.isDead || TeamUtil.isFriend(player) || TeamUtil.isSameTeam(player) || TeamUtil.isBot(player)) {
                continue;
            }
            double distance = RotationUtil.distanceToEntity(player);
            if (distance <= bestDistance) {
                best = player;
                bestDistance = distance;
            }
        }
        return best;
    }

    private boolean heldItemAllowed() {
        if (!this.restrictHeldItem.getValue()) {
            return true;
        }
        ItemStack held = mc.thePlayer.getHeldItem();
        String name = held == null ? "hand" : String.valueOf(net.minecraft.item.Item.itemRegistry.getNameForObject(held.getItem()));
        for (String entry : this.whitelistedItems.getValue().toLowerCase().split("[, ]+")) {
            if (!entry.isEmpty() && name != null && name.toLowerCase().contains(entry)) {
                return true;
            }
        }
        return held != null && this.whitelistedItems.getValue().toLowerCase().contains("weapon") && ItemUtil.isHoldingWeapon();
    }

    private boolean conditionsMet(double x, double z) {
        if (this.requireMouseDown.getValue() && !PlayerUtil.isAttacking() && !PlayerUtil.isUsingItem()) {
            return false;
        }
        if (this.requireLeftMouse.getValue() && !PlayerUtil.isAttacking()) {
            return false;
        }
        if (this.requireMovingForward.getValue() && !MoveUtil.isForwardPressed()) {
            return false;
        }
        if (!this.inAir.getValue() && !mc.thePlayer.onGround && this.mode.getValue() != 0 && !this.tickTiming.getValue()) {
            return false;
        }
        if (!this.heldItemAllowed()) {
            return false;
        }
        EntityPlayer enemy = this.nearestEnemy();
        if (this.distanceToTarget.getValue() > 0.0F && enemy == null) {
            return false;
        }
        if (this.requireAim.getValue() && enemy != null && RotationUtil.angleToEntity(enemy) > 30.0F) {
            return false;
        }
        if (this.lookingAtPlayer.getValue() && (mc.objectMouseOver == null
                || mc.objectMouseOver.typeOfHit != MovingObjectPosition.MovingObjectType.ENTITY
                || !(mc.objectMouseOver.entityHit instanceof EntityPlayer))) {
            return false;
        }
        if (this.directionCheck.getValue()) {
            // only when the hit pushes us backwards, away from where we face
            float kbYaw = (float) Math.toDegrees(Math.atan2(-x, z));
            if (Math.abs(MathHelper.wrapAngleTo180_float(kbYaw - mc.thePlayer.rotationYaw)) < 90.0F) {
                return false;
            }
        }
        return true;
    }

    // jumping where the knockback carries us has to land on something
    private boolean safeToJump() {
        if (!this.edgeSafety.getValue()) {
            return true;
        }
        double length = Math.sqrt(this.kbX * this.kbX + this.kbZ * this.kbZ);
        if (length < 1.0E-4) {
            return true;
        }
        double dx = this.kbX / length * 2.5;
        double dz = this.kbZ / length * 2.5;
        AxisAlignedBB box = mc.thePlayer.getEntityBoundingBox().offset(dx, 0.0, dz);
        return !PlayerUtil.isOverVoid(box) && !PlayerUtil.isOverVoid();
    }

    @EventTarget
    public void onKnockback(KnockbackEvent event) {
        if (!this.isEnabled() || event.isCancelled()) {
            this.pendingExplosion = false;
            this.fakeKnockback = true;
            return;
        }
        if (this.fakeKnockback) {
            this.fakeKnockback = true;
            if (!this.pendingExplosion) {
                return;
            }
        }
        this.fakeKnockback = true;
        if (this.pendingExplosion) {
            this.pendingExplosion = false;
            event.setX(event.getX() * this.explosionsHorizontal.getValue() / 100.0);
            event.setZ(event.getZ() * this.explosionsHorizontal.getValue() / 100.0);
            event.setY(event.getY() * this.explosionsVertical.getValue() / 100.0);
            return;
        }
        if (!this.conditionsMet(event.getX(), event.getZ())) {
            return;
        }
        if (this.mode.getValue() == 0) {
            if (this.horizontal.getValue() != 100) {
                event.setX(event.getX() * this.horizontal.getValue() / 100.0);
                event.setZ(event.getZ() * this.horizontal.getValue() / 100.0);
            }
            if (this.vertical.getValue() != 100) {
                event.setY(event.getY() * this.vertical.getValue() / 100.0);
            }
            return;
        }
        if (event.getY() <= 0.0 || RandomUtil.nextFloat(0.0F, 100.0F) >= this.resetChance.getValue()) {
            return;
        }
        this.kbX = event.getX();
        this.kbZ = event.getZ();
        // tick timing keeps the reset armed until we touch ground, otherwise it's now or never
        this.resetTicks = this.tickTiming.getValue() ? 6 : 1;
        if (this.mode.getValue() == 2) {
            this.forwardTicks = 3;
            this.sprintTap = this.sprintResetSync.getValue();
        }
    }

    @EventTarget
    public void onPostUpdate(PostUpdateEvent event) {
        if (this.delaying
            && (mc.thePlayer.onGround
                || this.isInLiquidOrWeb()
                || Core.lagManager.getDelayTicks() >= (long) Math.max(1, Math.round(this.maximumDelay.getValue() / 50.0F)))) {
            Core.lagManager.setDelayState(false, DelayModules.VELOCITY);
            this.delaying = false;
        }
    }

    @EventTarget
    public void onMoveInput(MoveInputEvent event) {
        if (!this.isEnabled()) {
            this.resetTicks = 0;
            this.forwardTicks = 0;
            return;
        }
        if (this.resetTicks > 0) {
            --this.resetTicks;
            if (mc.thePlayer.onGround
                && !mc.thePlayer.isPotionActive(Potion.jump)
                && !this.isInLiquidOrWeb()
                && this.safeToJump()) {
                mc.thePlayer.movementInput.jump = true;
                this.resetTicks = 0;
            }
        }
        if (this.forwardTicks > 0) {
            --this.forwardTicks;
            if (this.sprintTap) {
                // drop sprint for a tick so the next hit lands as a fresh sprint hit
                this.sprintTap = false;
                mc.thePlayer.setSprinting(false);
            }
            if (mc.thePlayer.movementInput.moveForward <= 0.0F) {
                mc.thePlayer.movementInput.moveForward = 1.0F;
            }
        }
    }

    @EventTarget
    public void onPacketReceiveSync(PacketReceiveSyncEvent event) {
        if (event.getPacket() instanceof S12PacketEntityVelocity) {
            S12PacketEntityVelocity packet = (S12PacketEntityVelocity) event.getPacket();
            if (packet.getEntityID() == mc.thePlayer.getEntityId() && this.delaying) {
                Core.lagManager.setDelayState(false, DelayModules.VELOCITY);
                this.delaying = false;
            }
        }
    }

    @EventTarget
    public void onReceivePacket(ReceivePacketEvent event) {
        if (!this.isEnabled() || event.isCancelled()) {
            return;
        }
        if (event.getPacket() instanceof S12PacketEntityVelocity) {
            S12PacketEntityVelocity packet = (S12PacketEntityVelocity) event.getPacket();
            if (packet.getEntityID() == mc.thePlayer.getEntityId()) {
                LongJump longJump = (LongJump) Core.moduleManager.modules.get(LongJump.class);
                if (this.delay.getValue()
                    && !this.delaying
                    && Core.lagManager.getDelayModule() == DelayModules.NONE
                    && !mc.thePlayer.onGround
                    && !this.isInLiquidOrWeb()
                    && !this.pendingExplosion
                    && !this.fakeKnockback
                    && (!longJump.isEnabled() || !longJump.isWaitingForFireball())
                    && RandomUtil.nextFloat(0.0F, 100.0F) < this.delayChance.getValue()) {
                    Core.lagManager.setDelayState(true, DelayModules.VELOCITY);
                    Core.lagManager.delayedPackets.offer(packet);
                    event.setCancelled(true);
                    this.delaying = true;
                }
            }
        } else if (event.getPacket() instanceof S27PacketExplosion) {
            S27PacketExplosion packet = (S27PacketExplosion) event.getPacket();
            if (packet.func_149149_c() != 0.0F || packet.func_149144_d() != 0.0F || packet.func_149147_e() != 0.0F) {
                this.pendingExplosion = true;
                if (this.explosionsHorizontal.getValue() == 0 && this.explosionsVertical.getValue() == 0) {
                    event.setCancelled(true);
                }
            }
        } else if (event.getPacket() instanceof S19PacketEntityStatus) {
            S19PacketEntityStatus packet = (S19PacketEntityStatus) event.getPacket();
            Entity entity = packet.getEntity(mc.theWorld);
            if (entity != null && entity.equals(mc.thePlayer) && packet.getOpCode() == 2) {
                this.fakeKnockback = false;
            }
        }
    }

    @EventTarget
    public void onLoadWorld(LoadWorldEvent event) {
        this.onDisabled();
    }

    @Override
    public void onDisabled() {
        this.pendingExplosion = false;
        this.fakeKnockback = true;
        this.resetTicks = 0;
        this.forwardTicks = 0;
    }

    @Override
    public String[] suffix() {
        return new String[]{this.mode.getModeString()};
    }
}
