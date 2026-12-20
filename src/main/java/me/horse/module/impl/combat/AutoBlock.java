package me.horse.module.impl.combat;

import me.horse.event.Listener;
import me.horse.event.Subscribe;
import me.horse.event.impl.AttackEvent;
import me.horse.event.impl.PlaceEvent;
import me.horse.event.impl.TickEvent;
import me.horse.event.impl.UpdateEvent;
import me.horse.mixin.IAccessorEntityPlayer;
import me.horse.module.Category;
import me.horse.module.Module;
import me.horse.module.ModuleInfo;
import me.horse.setting.BooleanSetting;
import me.horse.setting.NumberSetting;
import me.horse.util.LagManager;
import me.horse.util.TargetUtil;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemSword;
import net.minecraft.util.MovingObjectPosition;
import org.lwjgl.input.Mouse;

import java.util.concurrent.ThreadLocalRandom;

// taps block for a tick or two when you're about to get hit, then lets go so you can swing again
@ModuleInfo(name = "AutoBlock", description = "Blocks your sword for you in fights", category = Category.COMBAT)
public final class AutoBlock extends Module {
    private final NumberSetting range = register(new NumberSetting("Range", 2, 1, 6, 0.1).unit(" blocks"));
    private final NumberSetting maxHurtTime = register(new NumberSetting("Max hurt time", 250, 0, 500, 50).unit("ms"));
    private final NumberSetting maxHold = register(new NumberSetting("Max hold duration", 50, 50, 500, 50).unit("ms"));
    private final NumberSetting randomHold = register(new NumberSetting("Random hold duration", 0, 0, 250, 50).unit("ms"));
    private final NumberSetting cooldown = register(new NumberSetting("Cooldown", 250, 0, 1000, 50).unit("ms"));
    private final BooleanSetting forceAnimation = register(new BooleanSetting("Force block animation", false));
    private final NumberSetting lagChance = register(new NumberSetting("Lag chance", 0, 0, 100, 1).unit("%"));
    private final NumberSetting lagDuration = register(new NumberSetting("Lag duration", 200, 50, 500, 50).unit("ms")).visibleWhen(() -> lagChance.getDouble() > 0);
    private final BooleanSetting flushOnAttack = register(new BooleanSetting("Flush on attack", true)).visibleWhen(() -> lagChance.getDouble() > 0);
    private final BooleanSetting flushOnInteract = register(new BooleanSetting("Flush on interact item", true)).visibleWhen(() -> lagChance.getDouble() > 0);
    private final BooleanSetting outOfRange = register(new BooleanSetting("Disable block out of range", true));
    private final BooleanSetting chasing = register(new BooleanSetting("Disable while chasing", true));
    private final BooleanSetting ignoreMobs = register(new BooleanSetting("Ignore mobs", true));
    private final BooleanSetting ignoreTeammates = register(new BooleanSetting("Ignore teammates", true));
    private final BooleanSetting leftClick = register(new BooleanSetting("Only while left clicking", true));
    private final BooleanSetting rightClick = register(new BooleanSetting("Only while right clicking", false));
    private final BooleanSetting targeting = register(new BooleanSetting("Only while targeting", true));

    private boolean blocking, overriding, faking, faked;
    private int holdTicks, holdFor, cooldownTicks, lagTicks;
    private double lastDist = -1;

    public AutoBlock() {
        group("Main", range, maxHurtTime, maxHold, randomHold, cooldown, forceAnimation);
        group("Lag", lagChance, lagDuration, flushOnAttack, flushOnInteract);
        group("Conditions", outOfRange, chasing, ignoreMobs, ignoreTeammates, leftClick, rightClick, targeting);
    }

    @Override
    protected void onDisable() {
        release();
        stopLag();
    }

    private void release() {
        if (overriding && mc.thePlayer != null) {
            int key = mc.gameSettings.keyBindUseItem.getKeyCode();
            KeyBinding.setKeyBindState(key, key < 0 ? Mouse.isButtonDown(key + 100) : org.lwjgl.input.Keyboard.isKeyDown(key));
        }
        overriding = blocking = false;
    }

    private void stopLag() {
        lagTicks = 0;
        LagManager.clear(this);
    }

    private EntityLivingBase target() {
        if (targeting.isEnabled()) {
            MovingObjectPosition mop = mc.objectMouseOver;
            Entity e = mop != null ? mop.entityHit : null;
            return e instanceof EntityLivingBase && valid((EntityLivingBase) e) ? (EntityLivingBase) e : null;
        }
        EntityLivingBase best = null;
        double bestDist = range.getDouble() + 3;
        for (Entity e : mc.theWorld.loadedEntityList) {
            if (!(e instanceof EntityLivingBase) || !valid((EntityLivingBase) e)) continue;
            double d = mc.thePlayer.getDistanceToEntity(e);
            if (d < bestDist) {
                bestDist = d;
                best = (EntityLivingBase) e;
            }
        }
        return best;
    }

    private boolean valid(EntityLivingBase e) {
        if (e == mc.thePlayer || !TargetUtil.alive(e)) return false;
        if (e instanceof EntityPlayer) {
            EntityPlayer p = (EntityPlayer) e;
            return !TargetUtil.bot(p) && !(ignoreTeammates.isEnabled() && TargetUtil.teammate(p));
        }
        return !ignoreMobs.isEnabled();
    }

    private void use(boolean down) {
        KeyBinding.setKeyBindState(mc.gameSettings.keyBindUseItem.getKeyCode(), down);
        if (down) KeyBinding.onTick(mc.gameSettings.keyBindUseItem.getKeyCode());
        overriding = true;
    }

    @Subscribe(priority = -100)
    private final Listener<TickEvent> onTick = e -> {
        if (!isInGame()) return;
        if (cooldownTicks > 0) cooldownTicks--;
        if (lagTicks > 0 && --lagTicks == 0) LagManager.clear(this);
        faking = false;
        if (faked && !mc.thePlayer.isUsingItem()) ((IAccessorEntityPlayer) mc.thePlayer).tree$setItemInUseCount(0);
        faked = false;
        if (!mc.inGameHasFocus || !(mc.thePlayer.getHeldItem() != null && mc.thePlayer.getHeldItem().getItem() instanceof ItemSword)) {
            if (overriding) release();
            return;
        }
        boolean inputOk = (!leftClick.isEnabled() || Mouse.isButtonDown(0)) && (!rightClick.isEnabled() || Mouse.isButtonDown(1));
        EntityLivingBase t = inputOk ? target() : null;
        double dist = t == null ? -1 : mc.thePlayer.getDistanceToEntity(t);
        boolean chase = chasing.isEnabled() && t != null && lastDist >= 0 && dist > lastDist + 0.02 && mc.thePlayer.movementInput.moveForward > 0;
        lastDist = dist;
        boolean inRange = t != null && dist <= range.getDouble();
        int hurtLimit = maxHurtTime.getInt() / 50;
        boolean eligible = t != null && !chase && mc.thePlayer.hurtTime <= hurtLimit && (inRange || !outOfRange.isEnabled());
        if (mc.thePlayer.hurtTime == 10) cooldownTicks = 0;
        faking = forceAnimation.isEnabled() && t != null && inRange;

        if (blocking) {
            if (++holdTicks >= holdFor || !eligible) {
                use(false);
                blocking = false;
                if (ThreadLocalRandom.current().nextDouble(100) < lagChance.getDouble()) {
                    lagTicks = Math.max(1, lagDuration.getInt() / 50);
                    LagManager.set(this, 0, LagManager.HOLD, false);
                }
            } else use(true);
        } else if (cooldownTicks == 0 && eligible && inRange) {
            use(true);
            blocking = true;
            holdTicks = 0;
            holdFor = Math.max(1, (maxHold.getInt() + ThreadLocalRandom.current().nextInt(randomHold.getInt() + 1)) / 50);
            cooldownTicks = Math.max(1, cooldown.getInt() / 50);
            stopLag();
        } else if (overriding) release();
    };

    @Subscribe
    private final Listener<UpdateEvent> onUpdate = e -> {
        if (e.isPre() || !faking || mc.thePlayer.isUsingItem()) return;
        ((IAccessorEntityPlayer) mc.thePlayer).tree$setItemInUseCount(1);
        faked = true;
    };

    @Subscribe
    private final Listener<AttackEvent> onAttack = e -> {
        if (lagTicks > 0 && flushOnAttack.isEnabled()) stopLag();
    };

    @Subscribe
    private final Listener<PlaceEvent> onPlace = e -> {
        if (lagTicks > 0 && flushOnInteract.isEnabled()) stopLag();
    };
}
