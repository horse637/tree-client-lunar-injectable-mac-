package me.horse.core.module.modules;

import me.horse.port.bridge.EngineState;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import me.horse.core.Core;
import me.horse.core.event.EventTarget;
import me.horse.core.event.events.KeyEvent;
import me.horse.core.event.events.PostTickEvent;
import me.horse.core.module.Module;
import me.horse.core.property.properties.BooleanProperty;
import me.horse.core.property.properties.FloatProperty;
import me.horse.core.property.properties.ModeProperty;
import me.horse.core.util.ItemUtil;
import me.horse.core.util.PlayerUtil;
import me.horse.core.util.RandomUtil;
import me.horse.core.util.RotationUtil;
import me.horse.core.util.TeamUtil;
import me.horse.core.util.TimerUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;

public class AimAssist extends Module {
    private static final Minecraft mc = Minecraft.getMinecraft();

    private final TimerUtil clickTimer = new TimerUtil();
    private final float[] quantizedRotations = new float[]{-180.0F, 0.0F};
    private final float[] rawRotations = new float[]{-180.0F, 0.0F};
    private EntityLivingBase locked;
    private boolean mouseMoved;

    public final ModeProperty mode = new ModeProperty("mode", 0, new String[]{"Regular", "Lock"});
    public final BooleanProperty lockOnVertical = new BooleanProperty("lock-on-vertical", false);
    public final FloatProperty horizontalSpeed = new FloatProperty("horizontal-speed", 30.0F, 0.0F, 100.0F, () -> this.mode.getValue() == 0);
    public final FloatProperty verticalSpeed = new FloatProperty("vertical-speed", 0.0F, 0.0F, 100.0F, () -> this.mode.getValue() == 0);
    public final FloatProperty predict = new FloatProperty("predict", 0.0F, 0.0F, 5.0F);
    public final FloatProperty randomization = new FloatProperty("randomization", 20.0F, 0.0F, 100.0F);
    public final FloatProperty horizontal = new FloatProperty("horizontal", 0.0F, 0.0F, 100.0F);
    public final FloatProperty vertical = new FloatProperty("vertical", 100.0F, 0.0F, 100.0F);
    public final ModeProperty targetMode = new ModeProperty("target-mode", 0, new String[]{"Single", "Switch"});
    public final ModeProperty sortBy = new ModeProperty("sort-by", 0, new String[]{"Distance", "Health", "Angle"});
    public final BooleanProperty increasedFovWhileLocked = new BooleanProperty("increased-fov-while-locked", false);
    public final FloatProperty minRange = new FloatProperty("min-range", 0.0F, 0.0F, 8.0F);
    public final FloatProperty maxRange = new FloatProperty("max-range", 5.5F, 1.0F, 8.0F);
    public final FloatProperty minFov = new FloatProperty("min-fov", 0.0F, 0.0F, 360.0F);
    public final FloatProperty maxFov = new FloatProperty("max-fov", 180.0F, 1.0F, 360.0F);
    public final BooleanProperty sprinting = new BooleanProperty("sprinting", false);
    public final BooleanProperty mousePressed = new BooleanProperty("mouse-pressed", true);
    public final BooleanProperty mouseMovedCheck = new BooleanProperty("mouse-moved", false);
    public final BooleanProperty disableWhileBreakingBlocks = new BooleanProperty("disable-while-breaking-blocks", true);
    public final BooleanProperty holdingWeapon = new BooleanProperty("holding-weapon", false);
    public final BooleanProperty ignoreInvisibles = new BooleanProperty("ignore-invisibles", false);
    public final BooleanProperty notBehindBlocks = new BooleanProperty("not-behind-blocks", false);

    public AimAssist() {
        super("AimAssist", false, 0);
    }

    private float fovLimit(EntityLivingBase entity) {
        float fov = this.maxFov.getValue();
        if (this.increasedFovWhileLocked.getValue() && entity == this.locked) {
            fov = Math.min(360.0F, fov * 2.0F);
        }
        return fov;
    }

    private boolean isValidTarget(EntityLivingBase entity) {
        if (entity == mc.thePlayer || entity == mc.thePlayer.ridingEntity) {
            return false;
        }
        if (entity == mc.getRenderViewEntity() || entity == mc.getRenderViewEntity().ridingEntity) {
            return false;
        }
        if (entity.deathTime > 0 || entity.isDead) {
            return false;
        }
        double distance = RotationUtil.distanceToEntity(entity);
        if (distance > this.maxRange.getValue() || distance < this.minRange.getValue()) {
            return false;
        }
        if (RotationUtil.angleToEntity(entity) > this.fovLimit(entity) / 2.0F) {
            return false;
        }
        if (this.ignoreInvisibles.getValue() && entity.isInvisible()) {
            return false;
        }
        if (this.notBehindBlocks.getValue() && RotationUtil.rayTraceEntityBlocks(entity) != null) {
            return false;
        }
        if (!(entity instanceof EntityPlayer)) {
            return false;
        }
        EntityPlayer player = (EntityPlayer) entity;
        if (TeamUtil.isFriend(player)) {
            return false;
        }
        if (TeamUtil.isEnemy(player)) {
            return true;
        }
        return !TeamUtil.isSameTeam(player) && !TeamUtil.isBot(player);
    }

    private EntityLivingBase findTarget() {
        if (this.targetMode.getValue() == 0 && this.locked != null && this.isValidTarget(this.locked)) {
            return this.locked;
        }
        KillAura killAura = (KillAura) Core.moduleManager.modules.get(KillAura.class);
        if (killAura.isEnabled()) {
            EntityLivingBase target = killAura.getTarget();
            if (target != null && this.isValidTarget(target)) {
                return target;
            }
        }
        EntityLivingBase aura = EngineState.auraTarget();
        if (aura != null && this.isValidTarget(aura)) return aura;
        Comparator<EntityPlayer> order;
        switch (this.sortBy.getValue()) {
            case 1:
                order = Comparator.comparingDouble(TeamUtil::getEffectiveHealth);
                break;
            case 2:
                order = Comparator.comparingDouble(RotationUtil::angleToEntity);
                break;
            default:
                order = Comparator.comparingDouble(RotationUtil::distanceToEntity);
        }
        List<EntityPlayer> players = mc.theWorld.loadedEntityList.stream()
                .filter(entity -> entity instanceof EntityPlayer)
                .map(entity -> (EntityPlayer) entity)
                .filter(this::isValidTarget)
                .sorted(order)
                .collect(Collectors.toList());
        return players.isEmpty() ? null : players.get(0);
    }

    // aim point inside the box: 0 = nearest edge to the crosshair, 100 = center
    private float[] aimPoint(EntityLivingBase target) {
        double border = target.getCollisionBorderSize();
        double ahead = this.predict.getValue();
        AxisAlignedBB box = target.getEntityBoundingBox().expand(border, border, border)
                .offset((target.posX - target.lastTickPosX) * ahead, 0.0, (target.posZ - target.lastTickPosZ) * ahead);
        Vec3 eyes = mc.thePlayer.getPositionEyes(1.0F);
        Vec3 look = mc.thePlayer.getLook(1.0F);
        double reach = RotationUtil.distanceToBox(box);
        Vec3 aimed = eyes.addVector(look.xCoord * reach, look.yCoord * reach, look.zCoord * reach);
        Vec3 nearest = RotationUtil.clampVecToBox(aimed, box);
        Vec3 center = RotationUtil.getCenter(box);
        double h = this.horizontal.getValue() / 100.0;
        double v = this.vertical.getValue() / 100.0;
        double x = nearest.xCoord + (center.xCoord - nearest.xCoord) * h;
        double y = nearest.yCoord + (center.yCoord - nearest.yCoord) * v;
        double z = nearest.zCoord + (center.zCoord - nearest.zCoord) * h;
        return RotationUtil.getRotations(x - eyes.xCoord, y - eyes.yCoord, z - eyes.zCoord);
    }

    private float step(float delta, float speed) {
        float rand = this.randomization.getValue() / 100.0F;
        float factor = speed / 100.0F * (1.0F + RandomUtil.nextFloat(-rand, rand));
        return delta * MathHelper.clamp_float(factor, 0.0F, 1.0F);
    }

    @EventTarget
    public void onPostTick(PostTickEvent event) {
        boolean moved = this.mouseMoved;
        this.mouseMoved = false;
        if (!this.isEnabled() || mc.currentScreen != null) {
            this.locked = null;
            return;
        }
        if (this.holdingWeapon.getValue() && !ItemUtil.isHoldingWeapon()) {
            return;
        }
        if (this.sprinting.getValue() && !mc.thePlayer.isSprinting()) {
            return;
        }
        boolean attacking = PlayerUtil.isAttacking();
        if (this.disableWhileBreakingBlocks.getValue() && attacking
                && mc.objectMouseOver != null && mc.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
            return;
        }
        if (this.mousePressed.getValue() && !attacking && this.clickTimer.hasTimeElapsed(350L)) {
            this.locked = null;
            return;
        }
        if (this.quantizedRotations[0] != mc.thePlayer.rotationYaw) {
            moved = moved || this.quantizedRotations[0] != -180.0F;
            this.quantizedRotations[0] = mc.thePlayer.rotationYaw;
            this.rawRotations[0] = mc.thePlayer.rotationYaw;
        }
        if (this.quantizedRotations[1] != mc.thePlayer.rotationPitch) {
            this.quantizedRotations[1] = mc.thePlayer.rotationPitch;
            this.rawRotations[1] = mc.thePlayer.rotationPitch;
        }
        if (this.mouseMovedCheck.getValue() && !moved) {
            return;
        }
        EntityLivingBase target = this.findTarget();
        this.locked = target;
        if (target == null || RotationUtil.angleToEntity(target) < this.minFov.getValue() / 2.0F) {
            return;
        }
        float[] wanted = this.aimPoint(target);
        float yawDelta = MathHelper.wrapAngleTo180_float(wanted[0] - this.rawRotations[0]);
        float pitchDelta = wanted[1] - this.rawRotations[1];
        if (this.mode.getValue() == 0) {
            yawDelta = this.step(yawDelta, this.horizontalSpeed.getValue());
            pitchDelta = this.lockOnVertical.getValue() ? pitchDelta : this.step(pitchDelta, this.verticalSpeed.getValue());
        } else if (!this.lockOnVertical.getValue()) {
            pitchDelta = 0.0F;
        }
        if (Math.abs(yawDelta) < 0.05F && Math.abs(pitchDelta) < 0.05F) {
            return;
        }
        this.rawRotations[0] += yawDelta;
        this.rawRotations[1] = MathHelper.clamp_float(this.rawRotations[1] + pitchDelta, -90.0F, 90.0F);
        this.quantizedRotations[0] = RotationUtil.quantizeAngle(this.rawRotations[0], this.quantizedRotations[0]);
        this.quantizedRotations[1] = MathHelper.clamp_float(RotationUtil.quantizeAngle(this.rawRotations[1], this.quantizedRotations[1]), -90.0F, 90.0F);
        Core.rotationManager.setRotation(this.quantizedRotations[0], this.quantizedRotations[1], 0, false);
    }

    @EventTarget
    public void onKey(KeyEvent event) {
        if (event.getKey() == mc.gameSettings.keyBindAttack.getKeyCode()) {
            AutoClicker autoClicker = (AutoClicker) Core.moduleManager.modules.get(AutoClicker.class);
            if (!autoClicker.isEnabled() && !EngineState.autoClicking()) {
                this.clickTimer.reset();
            }
        }
    }

    @Override
    public void onDisabled() {
        this.locked = null;
    }
}
