package me.horse.module.impl.combat;

import me.horse.Tree;
import me.horse.core.module.modules.AutoClicker;
import me.horse.core.module.modules.KillAura;
import me.horse.event.Listener;
import me.horse.event.Subscribe;
import me.horse.event.impl.AttackEvent;
import me.horse.event.impl.Render3DEvent;
import me.horse.event.impl.TickEvent;
import me.horse.event.impl.UpdateEvent;
import me.horse.module.Category;
import me.horse.module.Module;
import me.horse.module.ModuleInfo;
import me.horse.setting.BooleanSetting;
import me.horse.setting.ModeSetting;
import me.horse.setting.NumberSetting;
import me.horse.util.InvUtil;
import me.horse.util.LagManager;
import me.horse.util.MsTimer;
import me.horse.util.Render3D;
import me.horse.util.Rotations;
import me.horse.util.TargetUtil;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import org.lwjgl.input.Mouse;

import java.util.concurrent.ThreadLocalRandom;

// 1.8 knockback goes the way the attacker is facing. so we hold the hit, turn for one tick, then let it land
@ModuleInfo(name = "Displace", description = "Hits people at an angle to knock them where you want", category = Category.COMBAT)
public final class Displace extends Module {
    private final ModeSetting mode = register(new ModeSetting("Mode", "Void", "Static", "Void"));
    private final ModeSetting direction = register(new ModeSetting("Direction", "Strafe", "Left", "Right", "Random", "Strafe", "Strafe (inverted)")).visibleWhen(() -> mode.is("Static"));
    private final BooleanSetting lastStrafe = register(new BooleanSetting("Use last strafe direction", false)).visibleWhen(() -> mode.is("Static") && direction.get().startsWith("Strafe"));
    private final NumberSetting angle = register(new NumberSetting("Angle", 110, 45, 180, 1).unit("\u00b0")).visibleWhen(() -> mode.is("Static"));
    private final NumberSetting cooldown = register(new NumberSetting("Cooldown", 0.2, 0, 2, 0.05).unit("s"));
    private final BooleanSetting hideRotations = register(new BooleanSetting("Hide rotations", false));
    private final BooleanSetting overrideAttacks = register(new BooleanSetting("Override attacks", true));
    private final BooleanSetting renderArrow = register(new BooleanSetting("Render arrow", true));
    private final BooleanSetting seeWalls = register(new BooleanSetting("Through walls", true));
    private final BooleanSetting manual = register(new BooleanSetting("Manual", true));
    private final BooleanSetting autoClicker = register(new BooleanSetting("AutoClicker", true));
    private final BooleanSetting killAura = register(new BooleanSetting("KillAura", true));
    private final BooleanSetting playersOnly = register(new BooleanSetting("Players only", true));
    private final BooleanSetting kbItems = register(new BooleanSetting("Only knockback items", false));
    private final BooleanSetting weapon = register(new BooleanSetting("Holding weapon", false));
    private final BooleanSetting noKnockback = register(new BooleanSetting("Not taking knockback", false));
    private final BooleanSetting facingAway = register(new BooleanSetting("Target facing away", false));

    private final MsTimer since = new MsTimer();
    private EntityLivingBase target;
    private int phase, strafeSign;
    private float yaw;
    private boolean attacking, lagging;

    public Displace() {
        group("Main", mode, direction, lastStrafe, angle, cooldown, hideRotations, overrideAttacks, renderArrow, seeWalls);
        group("Use with", manual, autoClicker, killAura);
        group("Conditions", playersOnly, kbItems, weapon, noKnockback, facingAway);
    }

    @Override
    public String getSuffix() {
        return mode.is("Static") ? angle.format() : mode.get();
    }

    @Override
    protected void onDisable() {
        phase = 0;
        target = null;
        if (lagging) LagManager.clear(this);
        lagging = false;
    }

    private boolean source(EntityLivingBase t) {
        KillAura aura = Tree.get().getModuleManager().get(KillAura.class);
        if (aura.isEnabled() && aura.getTarget() == t) return killAura.isEnabled();
        AutoClicker clicker = Tree.get().getModuleManager().get(AutoClicker.class);
        if (clicker.isEnabled() && Mouse.isButtonDown(0)) return autoClicker.isEnabled();
        return manual.isEnabled();
    }

    // yaw that would knock them toward the closest drop, NaN if there's none nearby
    private float voidYaw(EntityLivingBase t) {
        double best = Double.MAX_VALUE, bx = 0, bz = 0;
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4, dx = Math.cos(a), dz = Math.sin(a);
            for (int step = 1; step <= 6; step++) {
                double d = step * 0.5;
                Vec3 top = new Vec3(t.posX + dx * d, t.posY + t.getEyeHeight(), t.posZ + dz * d);
                if (mc.theWorld.rayTraceBlocks(top, top.addVector(0, -10, 0), false, true, false) == null) {
                    if (d < best) {
                        best = d;
                        bx = dx;
                        bz = dz;
                    }
                    break;
                }
            }
        }
        return best == Double.MAX_VALUE ? Float.NaN : MathHelper.wrapAngleTo180_float((float) Math.toDegrees(Math.atan2(-bx, bz)));
    }

    private float displacedYaw(EntityLivingBase t) {
        if (mode.is("Void")) return voidYaw(t);
        int sign;
        switch (direction.get()) {
            case "Left": sign = -1; break;
            case "Right": sign = 1; break;
            case "Random": sign = ThreadLocalRandom.current().nextBoolean() ? 1 : -1; break;
            case "Strafe": sign = strafeSign; break;
            default: sign = -strafeSign;
        }
        if (sign == 0) return Float.NaN;
        return mc.thePlayer.rotationYaw + (angle.getFloat() - ThreadLocalRandom.current().nextFloat() * 10) * sign;
    }

    private boolean allowed(EntityLivingBase t) {
        if (playersOnly.isEnabled() && !(t instanceof EntityPlayer)) return false;
        if (t instanceof EntityPlayer && (TargetUtil.bot((EntityPlayer) t) || TargetUtil.teammate((EntityPlayer) t))) return false;
        if (!seeWalls.isEnabled() && !mc.thePlayer.canEntityBeSeen(t)) return false;
        if (weapon.isEnabled() && !InvUtil.holdingWeapon()) return false;
        boolean kb = EnchantmentHelper.getKnockbackModifier(mc.thePlayer) > 0;
        // no extra knockback without sprint or a kb item, nothing to redirect
        if (kbItems.isEnabled() ? !kb : !kb && !mc.thePlayer.isSprinting()) return false;
        if (noKnockback.isEnabled() && mc.thePlayer.hurtTime > 0) return false;
        if (facingAway.isEnabled() && Math.abs(MathHelper.wrapAngleTo180_float(t.rotationYawHead - mc.thePlayer.rotationYaw)) >= 100) return false;
        return source(t);
    }

    @Subscribe(priority = 150)
    private final Listener<AttackEvent> onAttack = e -> {
        if (attacking) return;
        if (phase != 0) {
            if (overrideAttacks.isEnabled()) e.cancel();
            return;
        }
        if (!(e.getTarget() instanceof EntityLivingBase) || !since.passed(cooldown.getDouble() * 1000)) return;
        EntityLivingBase t = (EntityLivingBase) e.getTarget();
        if (!allowed(t)) return;
        float y = displacedYaw(t);
        if (Float.isNaN(y)) return;
        target = t;
        yaw = y;
        phase = 1;
        e.cancel();
    };

    // just before rotations are applied so nothing else overwrites the turn
    @Subscribe(priority = Subscribe.LOWEST + 1)
    private final Listener<UpdateEvent> onUpdate = e -> {
        if (e.isPre()) {
            float s = mc.thePlayer.movementInput.moveStrafe;
            int sign = s > 0 ? 1 : s < 0 ? -1 : 0;
            if (!lastStrafe.isEnabled() || sign != 0) strafeSign = sign;
            if (phase == 1) {
                if (hideRotations.isEnabled()) {
                    LagManager.set(this, 0, LagManager.HOLD, false);
                    lagging = true;
                }
                // pitch jitter so it doesn't look like a perfect snap
                float pitch = MathHelper.clamp_float(mc.thePlayer.rotationPitch + (ThreadLocalRandom.current().nextFloat() * 10 + 10) * (ThreadLocalRandom.current().nextBoolean() ? 1 : -1), -90, 90);
                Rotations.set(new float[]{yaw, pitch}, false);
                phase = 2;
            }
        } else if (phase == 3) {
            if (lagging) LagManager.clear(this);
            lagging = false;
            phase = 0;
        }
    };

    // start of the next tick: the turned rotation already went out, so the hit lands with it
    @Subscribe(priority = Subscribe.HIGHEST)
    private final Listener<TickEvent> onTick = e -> {
        if (phase != 2 || !isInGame()) return;
        if (target != null && TargetUtil.alive(target) && mc.thePlayer.getDistanceToEntity(target) <= 3.4) {
            attacking = true;
            mc.thePlayer.swingItem();
            mc.playerController.attackEntity(mc.thePlayer, target);
            attacking = false;
        }
        since.reset();
        target = null;
        phase = 3;
    };

    @Subscribe
    private final Listener<Render3DEvent> onRender = e -> {
        if (!isInGame() || !renderArrow.isEnabled()) return;
        MovingObjectPosition mop = mc.objectMouseOver;
        if (mop == null || !(mop.entityHit instanceof EntityLivingBase)) return;
        EntityLivingBase t = (EntityLivingBase) mop.entityHit;
        if (playersOnly.isEnabled() && !(t instanceof EntityPlayer)) return;
        float y = mode.is("Void") ? voidYaw(t) : mc.thePlayer.rotationYaw + angle.getFloat() * (strafeSign == 0 ? 1 : strafeSign);
        if (Float.isNaN(y)) return;
        Vec3 from = Render3D.interpolated(t, e.getPartialTicks()).addVector(0, 0.1, 0);
        double r = Math.toRadians(y);
        Vec3 to = from.addVector(-Math.sin(r) * 2, 0, Math.cos(r) * 2);
        Render3D.line(from, to, 0xFFFF5555, 2, e.getPartialTicks());
        Vec3 l = to.addVector(-Math.sin(r + 2.6) * 0.5, 0, Math.cos(r + 2.6) * 0.5);
        Vec3 rr = to.addVector(-Math.sin(r - 2.6) * 0.5, 0, Math.cos(r - 2.6) * 0.5);
        Render3D.line(to, l, 0xFFFF5555, 2, e.getPartialTicks());
        Render3D.line(to, rr, 0xFFFF5555, 2, e.getPartialTicks());
    };
}
