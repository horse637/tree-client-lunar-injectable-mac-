package me.horse.module.impl.combat;

import me.horse.event.Listener;
import me.horse.event.Subscribe;
import me.horse.event.impl.AttackEvent;
import me.horse.event.impl.FrameEvent;
import me.horse.event.impl.PacketEvent;
import me.horse.event.impl.Render3DEvent;
import me.horse.event.impl.TickEvent;
import me.horse.event.impl.WorldLoadEvent;
import me.horse.module.Category;
import me.horse.module.Module;
import me.horse.module.ModuleInfo;
import me.horse.setting.BooleanSetting;
import me.horse.setting.ColorSetting;
import me.horse.setting.NumberSetting;
import me.horse.setting.RangeSetting;
import me.horse.ui.Theme;
import me.horse.util.InvUtil;
import me.horse.util.MsTimer;
import me.horse.util.Render3D;
import me.horse.util.RotationUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.Packet;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.network.play.server.S00PacketKeepAlive;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.network.play.server.S14PacketEntity;
import net.minecraft.network.play.server.S18PacketEntityTeleport;
import net.minecraft.network.play.server.S19PacketEntityHeadLook;
import net.minecraft.network.play.server.S40PacketDisconnect;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import org.lwjgl.input.Mouse;

import java.util.ArrayDeque;
import java.util.Deque;

// holds incoming packets for a moment while the target walks away, so they stay hittable longer
@ModuleInfo(name = "Backtrack", description = "Hit players where they were a moment ago", category = Category.COMBAT)
public final class Backtrack extends Module {
    private final RangeSetting targetDistance = register(new RangeSetting("Target distance", 2, 5, 0, 8, 0.1));
    private final NumberSetting maximumDelay = register(new NumberSetting("Maximum delay", 85, 0, 500, 5).unit("ms"));
    private final NumberSetting maximumHurtTime = register(new NumberSetting("Maximum hurt time", 500, 0, 500, 50).unit("ms"));
    private final NumberSetting cooldown = register(new NumberSetting("Cooldown", 0, 0, 2000, 50).unit("ms"));
    private final BooleanSetting disableWhenHit = register(new BooleanSetting("Disable when hit", false));
    private final BooleanSetting showRealPosition = register(new BooleanSetting("Show real position", false));
    private final ColorSetting indicatorColour = register(new ColorSetting("Indicator colour", 0xFFFCFCFC, Theme.PRESETS)).visibleWhen(showRealPosition::isEnabled);
    private final NumberSetting lineWidth = register(new NumberSetting("Line width", 1, 0.5, 5, 0.5)).visibleWhen(showRealPosition::isEnabled);
    private final BooleanSetting filled = register(new BooleanSetting("Filled", false)).visibleWhen(showRealPosition::isEnabled);
    private final BooleanSetting applyHeadRotation = register(new BooleanSetting("Apply head rotation", true)).visibleWhen(showRealPosition::isEnabled);
    private final BooleanSetting smart = register(new BooleanSetting("Only when moving away", true));
    private final BooleanSetting mousePressed = register(new BooleanSetting("Mouse pressed", false));
    private final BooleanSetting holdingWeapon = register(new BooleanSetting("Holding weapon", false));

    public Backtrack() {
        group("Timing", targetDistance, maximumDelay, maximumHurtTime, cooldown, disableWhenHit, smart);
        group("Conditions", mousePressed, holdingWeapon);
        group("Indicator", showRealPosition, indicatorColour, lineWidth, filled, applyHeadRotation);
    }

    private final Deque<Held> queue = new ArrayDeque<>();
    private final MsTimer sinceAttack = new MsTimer();
    private final MsTimer sinceStop = new MsTimer();
    private volatile EntityPlayer target;
    private volatile boolean active;
    private volatile double realX, realY, realZ;
    private volatile float realYaw;
    private volatile boolean abort;
    private double shownX, shownY, shownZ, prevShownX, prevShownY, prevShownZ;
    private float shownYaw, prevShownYaw;

    private static final class Held {
        final Packet<?> packet;
        final long time = System.currentTimeMillis();

        Held(Packet<?> packet) {
            this.packet = packet;
        }
    }

    @Override
    protected void onDisable() {
        stop();
        target = null;
    }

    @Override
    public String getSuffix() {
        return maximumDelay.getInt() + "ms";
    }

    @Subscribe
    private final Listener<AttackEvent> onAttack = e -> {
        if (!(e.getTarget() instanceof EntityPlayer)) return;
        if (target != e.getTarget()) {
            stop();
            target = (EntityPlayer) e.getTarget();
            realX = target.serverPosX / 32.0;
            realY = target.serverPosY / 32.0;
            realZ = target.serverPosZ / 32.0;
            realYaw = target.rotationYaw;
            shownX = prevShownX = realX;
            shownY = prevShownY = realY;
            shownZ = prevShownZ = realZ;
            shownYaw = prevShownYaw = realYaw;
        }
        sinceAttack.reset();
    };

    private boolean shouldHold() {
        EntityPlayer t = target;
        if (t == null || t.isDead || !mc.theWorld.loadedEntityList.contains(t)) return false;
        if (sinceAttack.passed(1000)) return false;
        if (mousePressed.isEnabled() && !Mouse.isButtonDown(0)) return false;
        if (holdingWeapon.isEnabled() && !InvUtil.holdingWeapon()) return false;
        if (disableWhenHit.isEnabled() && mc.thePlayer.hurtTime > 0) return false;
        if (t.hurtTime * 50 > maximumHurtTime.getDouble()) return false;
        if (!active && !sinceStop.passed(cooldown.getDouble())) return false;
        double real = realDistance(t);
        double shown = RotationUtil.distance(t);
        // only worth it while they're moving away from us
        if (real < targetDistance.getLow() || real > targetDistance.getHigh()) return false;
        // once it stops helping (they came back towards us) drop it
        return !smart.isEnabled() || (active ? real - shown >= -0.05 : real - shown > 0.01);
    }

    private double realDistance(EntityPlayer t) {
        double hw = t.width / 2 + 0.1;
        AxisAlignedBB box = new AxisAlignedBB(realX - hw, realY - 0.1, realZ - hw, realX + hw, realY + t.height + 0.1, realZ + hw);
        Vec3 eyes = RotationUtil.eyes();
        return RotationUtil.closest(box, eyes).distanceTo(eyes);
    }

    @Subscribe(priority = Subscribe.LOWEST)
    private final Listener<PacketEvent.Receive> onPacket = e -> {
        if (!isInGame() || mc.getNetHandler() == null) return;
        Packet<?> p = e.getPacket();
        EntityPlayer t = target;
        if (t != null) track(p, t);
        if (active && (p instanceof S08PacketPlayerPosLook || disableWhenHit.isEnabled() && p instanceof S12PacketEntityVelocity
                && ((S12PacketEntityVelocity) p).getEntityID() == mc.thePlayer.getEntityId())) {
            abort = true;
            return;
        }
        if (!active || p instanceof S40PacketDisconnect || p instanceof S00PacketKeepAlive) return;
        if (!applyHeadRotation.isEnabled() && p instanceof S19PacketEntityHeadLook) return;
        synchronized (queue) {
            queue.add(new Held(p));
        }
        e.cancel();
    };

    private void track(Packet<?> p, EntityPlayer t) {
        if (p instanceof S14PacketEntity) {
            S14PacketEntity m = (S14PacketEntity) p;
            if (m.getEntity(mc.theWorld) == t) {
                realX += m.func_149062_c() / 32.0;
                realY += m.func_149061_d() / 32.0;
                realZ += m.func_149064_e() / 32.0;
                if (m.func_149060_h()) realYaw = m.func_149066_f() * 360 / 256f;
            }
        } else if (p instanceof S18PacketEntityTeleport) {
            S18PacketEntityTeleport m = (S18PacketEntityTeleport) p;
            if (m.getEntityId() == t.getEntityId()) {
                realX = m.getX() / 32.0;
                realY = m.getY() / 32.0;
                realZ = m.getZ() / 32.0;
                realYaw = m.getYaw() * 360 / 256f;
            }
        }
    }

    private void update() {
        if (!isInGame()) {
            synchronized (queue) {
                queue.clear();
            }
            active = false;
            return;
        }
        boolean hold = !abort && shouldHold();
        abort = false;
        if (active && !hold) {
            stop();
        } else if (hold) {
            active = true;
        }
        release(false);
    }

    @SuppressWarnings("unchecked")
    private void release(boolean all) {
        long cutoff = System.currentTimeMillis() - (long) maximumDelay.getDouble();
        while (true) {
            Held h;
            synchronized (queue) {
                h = queue.peek();
                if (h == null || !all && h.time > cutoff) return;
                queue.poll();
            }
            try {
                ((Packet<INetHandlerPlayClient>) h.packet).processPacket(mc.getNetHandler());
            } catch (Exception ignored) {
            }
        }
    }

    private void stop() {
        if (active) sinceStop.reset();
        active = false;
        if (mc.getNetHandler() != null) release(true);
        else synchronized (queue) {
            queue.clear();
        }
    }

    @Subscribe
    private final Listener<TickEvent> onTick = e -> {
        update();
        // indicator eases to the real spot over a few ticks instead of teleporting
        prevShownX = shownX;
        prevShownY = shownY;
        prevShownZ = shownZ;
        prevShownYaw = shownYaw;
        shownX += (realX - shownX) / 3;
        shownY += (realY - shownY) / 3;
        shownZ += (realZ - shownZ) / 3;
        shownYaw += RotationUtil.yawDiff(realYaw, shownYaw) / 3;
    };

    @Subscribe
    private final Listener<FrameEvent> onFrame = e -> update();

    @Subscribe
    private final Listener<WorldLoadEvent> onWorld = e -> {
        synchronized (queue) {
            queue.clear();
        }
        active = false;
        target = null;
    };

    @Subscribe
    private final Listener<Render3DEvent> onRender = e -> {
        Entity t = target;
        if (!showRealPosition.isEnabled() || !active || t == null) return;
        float pt = e.getPartialTicks();
        double x = prevShownX + (shownX - prevShownX) * pt;
        double y = prevShownY + (shownY - prevShownY) * pt;
        double z = prevShownZ + (shownZ - prevShownZ) * pt;
        float yaw = prevShownYaw + RotationUtil.yawDiff(shownYaw, prevShownYaw) * pt;
        Vec3 cam = Render3D.camera(pt);
        double hw = t.width / 2;
        AxisAlignedBB box = new AxisAlignedBB(-hw, 0, -hw, hw, t.height, hw);
        GlStateManager.pushMatrix();
        GlStateManager.translate(x - cam.xCoord, y - cam.yCoord, z - cam.zCoord);
        if (applyHeadRotation.isEnabled()) GlStateManager.rotate(180 - yaw, 0, 1, 0);
        GlStateManager.translate(cam.xCoord, cam.yCoord, cam.zCoord);
        Render3D.box(box, indicatorColour.getRgb(), lineWidth.getFloat(), filled.isEnabled(), pt);
        GlStateManager.popMatrix();
    };
}
