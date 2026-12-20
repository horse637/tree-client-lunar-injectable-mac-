package me.horse.core.module.modules;

import me.horse.core.Core;
import me.horse.core.event.EventTarget;
import me.horse.core.event.events.LeftClickMouseEvent;
import me.horse.core.event.events.TickEvent;
import me.horse.core.module.Module;
import me.horse.core.property.properties.BooleanProperty;
import me.horse.core.property.properties.FloatProperty;
import me.horse.core.property.properties.IntProperty;
import me.horse.core.util.PlayerUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MovingObjectPosition;

public class HitSelect extends Module {
    private static final Minecraft mc = Minecraft.getMinecraft();

    private long lastHit = 0L;
    private int combo = 0;
    private int lastSlot = -1;
    private int lastHurtTime = 0;

    public final FloatProperty pause = new FloatProperty("pause", 150.0F, 0.0F, 500.0F);
    public final IntProperty onlyInCombo = new IntProperty("only-in-combo", 0, 0, 10);
    public final BooleanProperty disableOnLowHealth = new BooleanProperty("disable-on-low-health", true);
    public final BooleanProperty fakeSwing = new BooleanProperty("fake-swing", false);
    public final BooleanProperty forceFirstHit = new BooleanProperty("force-first-hit", false);
    public final BooleanProperty onlyCriticalHits = new BooleanProperty("only-critical-hits", false);
    public final BooleanProperty onlyWhileJumping = new BooleanProperty("only-while-jumping", false);
    public final BooleanProperty resetComboOnSwap = new BooleanProperty("reset-combo-on-swap", true);
    public final BooleanProperty resetOnDamage = new BooleanProperty("reset-on-damage", true);
    public final BooleanProperty manual = new BooleanProperty("manual", true);
    public final BooleanProperty autoClicker = new BooleanProperty("auto-clicker", true);
    public final BooleanProperty killAura = new BooleanProperty("kill-aura", true);

    public HitSelect() {
        super("HitSelect", false, 0);
    }

    private boolean wouldCrit() {
        return !mc.thePlayer.onGround && mc.thePlayer.fallDistance > 0.0F && mc.thePlayer.motionY < 0.0
                && !mc.thePlayer.isOnLadder() && !mc.thePlayer.isInWater() && mc.thePlayer.ridingEntity == null;
    }

    // true = drop this hit, it would only cost us sprint while the target can't take damage
    private boolean decide(EntityLivingBase target) {
        if (this.disableOnLowHealth.getValue() && mc.thePlayer.getHealth() <= 6.0F) {
            return false;
        }
        if (this.onlyWhileJumping.getValue() && mc.thePlayer.onGround) {
            return false;
        }
        if (this.onlyInCombo.getValue() > 0 && this.combo < this.onlyInCombo.getValue()) {
            return false;
        }
        if (this.forceFirstHit.getValue() && this.combo == 0) {
            return false;
        }
        if (this.onlyCriticalHits.getValue()) {
            return !this.wouldCrit();
        }
        boolean invulnerable = target.hurtTime > 1;
        return invulnerable && System.currentTimeMillis() - this.lastHit < (long) this.pause.getValue().floatValue();
    }

    public boolean shouldCancelHit(EntityLivingBase target) {
        return this.isEnabled() && this.killAura.getValue() && this.filter(target);
    }

    private boolean filter(EntityLivingBase target) {
        if (this.decide(target)) {
            if (this.fakeSwing.getValue()) {
                PlayerUtil.swingItem();
            }
            return true;
        }
        this.lastHit = System.currentTimeMillis();
        ++this.combo;
        return false;
    }

    @EventTarget(priority = -100)
    public void onLeftClick(LeftClickMouseEvent event) {
        if (!this.isEnabled() || event.isCancelled()) {
            return;
        }
        if (mc.objectMouseOver == null
                || mc.objectMouseOver.typeOfHit != MovingObjectPosition.MovingObjectType.ENTITY
                || !(mc.objectMouseOver.entityHit instanceof EntityLivingBase)) {
            return;
        }
        boolean clicker = ((AutoClicker) Core.moduleManager.modules.get(AutoClicker.class)).isEnabled();
        if (clicker ? !this.autoClicker.getValue() : !this.manual.getValue()) {
            return;
        }
        if (this.filter((EntityLivingBase) mc.objectMouseOver.entityHit)) {
            event.setCancelled(true);
        }
    }

    @EventTarget
    public void onTick(TickEvent event) {
        if (!this.isEnabled() || mc.thePlayer == null) {
            return;
        }
        int slot = mc.thePlayer.inventory.currentItem;
        if (this.resetComboOnSwap.getValue() && slot != this.lastSlot) {
            this.combo = 0;
        }
        this.lastSlot = slot;
        if (this.resetOnDamage.getValue() && mc.thePlayer.hurtTime > this.lastHurtTime) {
            this.combo = 0;
        }
        this.lastHurtTime = mc.thePlayer.hurtTime;
    }

    @Override
    public void onDisabled() {
        this.combo = 0;
        this.lastHit = 0L;
    }
}
