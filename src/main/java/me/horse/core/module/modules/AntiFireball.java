package me.horse.core.module.modules;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import me.horse.core.Core;
import me.horse.core.event.EventTarget;
import me.horse.core.event.events.LoadWorldEvent;
import me.horse.core.event.events.Render3DEvent;
import me.horse.core.event.events.RightClickDelayEvent;
import me.horse.core.event.events.TickEvent;
import me.horse.core.event.events.UpdateEvent;
import me.horse.core.management.RotationState;
import me.horse.core.module.Module;
import me.horse.core.property.properties.BooleanProperty;
import me.horse.core.property.properties.FloatProperty;
import me.horse.core.property.properties.IntProperty;
import me.horse.core.property.properties.ModeProperty;
import me.horse.core.util.ItemUtil;
import me.horse.core.util.MoveUtil;
import me.horse.core.util.PacketUtil;
import me.horse.core.util.PlayerUtil;
import me.horse.core.util.RenderUtil;
import me.horse.core.util.RotationUtil;
import me.horse.core.util.TeamUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.network.play.client.C02PacketUseEntity;
import net.minecraft.network.play.client.C0APacketAnimation;
import net.minecraft.util.MathHelper;

public class AntiFireball extends Module {
    private static final Minecraft mc = Minecraft.getMinecraft();

    private final ArrayList<EntityFireball> trackedFireballs = new ArrayList<>();
    private final ArrayList<EntityFireball> ignoredFireballs = new ArrayList<>();
    private EntityFireball target = null;

    private static final double HIT_RANGE = 4.5;
    public final IntProperty fov = new IntProperty("fov", 360, 1, 360);
    public final FloatProperty range = new FloatProperty("range", 20.0F, 3.0F, 30.0F);
    public final BooleanProperty disableWhileFlying = new BooleanProperty("disable-while-flying", false);
    public final BooleanProperty disableWhileScaffold = new BooleanProperty("disable-while-scaffold", false);
    public final BooleanProperty rotateWithBlocks = new BooleanProperty("rotate-with-blocks", false);
    public final BooleanProperty rotateWithProjectiles = new BooleanProperty("rotate-with-projectiles", false);
    public final BooleanProperty silentSwing = new BooleanProperty("silent-swing", false);
    public final BooleanProperty rotations = new BooleanProperty("rotations", true, () -> false);
    public final ModeProperty moveFix = new ModeProperty("move-fix", 1, new String[]{"NONE", "SILENT", "STRICT"}, () -> false);
    public final ModeProperty showTarget = new ModeProperty("show-target", 0, new String[]{"NONE", "DEFAULT", "HUD"}, () -> false);

    public AntiFireball() {
        super("AntiFireball", false, 0);
    }

    private boolean isValidFireball(EntityFireball fireball) {
        if (fireball.getEntityBoundingBox().hasNaN()) {
            return false;
        }
        return RotationUtil.distanceToEntity(fireball) <= this.range.getValue().doubleValue()
                && RotationUtil.angleToEntity(fireball) <= this.fov.getValue().floatValue();
    }

    private void performSwing() {
        if (!this.silentSwing.getValue()) {
            mc.thePlayer.swingItem();
        } else {
            PacketUtil.sendPacket(new C0APacketAnimation());
        }
    }

    @EventTarget
    public void onTick(TickEvent event) {
        if (!this.isEnabled()) {
            return;
        }
        List<EntityFireball> loadedFireballs = mc.theWorld.loadedEntityList.stream()
                .filter(entity -> entity instanceof EntityFireball)
                .map(entity -> (EntityFireball) entity)
                .collect(Collectors.toList());
        this.trackedFireballs.removeIf(fireball -> !loadedFireballs.contains(fireball));
        this.ignoredFireballs.removeIf(fireball -> !loadedFireballs.contains(fireball));
        for (EntityFireball fireball : loadedFireballs) {
            if (this.trackedFireballs.contains(fireball) || this.ignoredFireballs.contains(fireball)) {
                continue;
            }
            if (RotationUtil.distanceToEntity(fireball) > 3.0) {
                this.trackedFireballs.add(fireball);
            } else {
                this.ignoredFireballs.add(fireball);
            }
        }
        if (mc.thePlayer.capabilities.allowFlying) {
            this.target = null;
            return;
        }
        this.target = this.trackedFireballs.stream()
                .filter(this::isValidFireball)
                .min(Comparator.comparingDouble(RotationUtil::distanceToEntity))
                .orElse(null);
    }

    @EventTarget(priority = -100)
    public void onUpdate(UpdateEvent event) {
        if (!this.isEnabled() || !TeamUtil.isEntityLoaded(this.target)) {
            return;
        }
        if (this.disableWhileFlying.getValue() && mc.thePlayer.capabilities.isFlying) {
            return;
        }
        if (this.disableWhileScaffold.getValue() && Core.moduleManager.modules.get(Scaffold.class).isEnabled()) {
            return;
        }
        if (RotationUtil.distanceToEntity(this.target) > HIT_RANGE + 3.0) {
            return;
        }
        if (this.rotations.getValue()
                && (this.rotateWithBlocks.getValue() || !ItemUtil.isHoldingBlock())
                && (this.rotateWithProjectiles.getValue() || !ItemUtil.isHoldingBow() && !ItemUtil.isHoldingFireball())) {
            float lastYaw = event.getLastYaw();
            float lastPitch = event.getLastPitch();
            float[] targetRotations = RotationUtil.getRotationsToBox(this.target.getEntityBoundingBox());
            float yaw = RotationUtil.quantizeAngle(RotationUtil.wrapAngleDiff(targetRotations[0], lastYaw), lastYaw);
            float pitch = RotationUtil.quantizeAngle(targetRotations[1], lastPitch);
            pitch = MathHelper.clamp_float(pitch, -90.0F, 90.0F);
            event.setRotation(yaw, pitch, 0);
            if (this.moveFix.getValue() != 0) {
                event.setMoveYaw(yaw, 0);
            }
        }
        if (!Core.packetStateTracker.attacked
                && !Core.packetStateTracker.digging
                && !Core.packetStateTracker.placing) {
            this.performSwing();
            if (RotationUtil.distanceToEntity(this.target) <= HIT_RANGE) {
                PacketUtil.sendPacket(new C02PacketUseEntity(this.target, C02PacketUseEntity.Action.ATTACK));
                PlayerUtil.attackEntity(this.target);
            }
        }
    }

    @EventTarget
    public void onRightClickDelay(RightClickDelayEvent event) {
        if (!this.isEnabled()) {
            return;
        }
        if (this.moveFix.getValue() == 1
                && RotationState.isRotated()
                && RotationState.getPriority() == 0.0F
                && MoveUtil.isForwardPressed()) {
            MoveUtil.fixStrafe(RotationState.getMoveYaw());
        }
    }

    @EventTarget
    public void onRender3D(Render3DEvent event) {
        if (!this.isEnabled()) {
            return;
        }
        if (this.showTarget.getValue() != 0 && TeamUtil.isEntityLoaded(this.target)) {
            Color color = new Color(-1);
            switch (this.showTarget.getValue()) {
                case 1: {
                    double dotProduct = (this.target.posX - this.target.lastTickPosX) * (mc.thePlayer.posX - this.target.posX)
                            + (this.target.posY - this.target.lastTickPosY) * (mc.thePlayer.posY + (double) mc.thePlayer.getEyeHeight() - this.target.posY - (double) this.target.height / 2.0)
                            + (this.target.posZ - this.target.lastTickPosZ) * (mc.thePlayer.posZ - this.target.posZ);
                    color = dotProduct < 0.0 ? new Color(0xFF5555) : new Color(0x55FF55);
                    break;
                }
                case 2: {
                    color = ((HUD) Core.moduleManager.modules.get(HUD.class)).getColor(System.currentTimeMillis());
                    break;
                }
            }
            RenderUtil.enableRenderState();
            RenderUtil.drawEntityBox(this.target, color.getRed(), color.getGreen(), color.getBlue(), 63, 0.1F);
            RenderUtil.disableRenderState();
        }
    }

    @EventTarget
    public void onLoadWorld(LoadWorldEvent event) {
        this.trackedFireballs.clear();
        this.ignoredFireballs.clear();
    }
}
