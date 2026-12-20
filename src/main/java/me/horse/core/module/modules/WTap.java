package me.horse.core.module.modules;

import me.horse.core.event.EventTarget;
import me.horse.core.event.events.RightClickDelayEvent;
import me.horse.core.event.events.SendPacketEvent;
import me.horse.core.module.Module;
import me.horse.core.property.properties.FloatProperty;
import me.horse.core.property.properties.BooleanProperty;
import me.horse.core.property.properties.ModeProperty;
import me.horse.core.util.ItemUtil;
import me.horse.core.util.RandomUtil;
import me.horse.core.util.TimerUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.network.play.client.C02PacketUseEntity;
import net.minecraft.potion.Potion;

public class WTap extends Module {
    private static final Minecraft mc = Minecraft.getMinecraft();

    private final TimerUtil timer = new TimerUtil();
    private boolean active = false;
    private boolean stopForward = false;
    private long delayTicks = 0L;
    private long durationTicks = 0L;

    public final ModeProperty mode = new ModeProperty("mode", 0, new String[]{"WTap", "STap", "SprintReset"});
    public final FloatProperty delay = new FloatProperty("delay", 100.0F, 0.0F, 500.0F);
    public final FloatProperty stopDuration = new FloatProperty("stop-duration", 50.0F, 50.0F, 250.0F);
    public final BooleanProperty randomize = new BooleanProperty("randomize", true);
    public final BooleanProperty damaged = new BooleanProperty("damaged", false);
    public final BooleanProperty holdingWeapon = new BooleanProperty("holding-weapon", false);

    public WTap() {
        super("WTap", false, 0);
    }

    private boolean canSprint() {
        return !(mc.thePlayer.movementInput.moveForward < 0.8F)
                && !mc.thePlayer.isCollidedHorizontally
                && (!((float) mc.thePlayer.getFoodStats().getFoodLevel() <= 6.0F) || mc.thePlayer.capabilities.allowFlying)
                && (mc.thePlayer.isSprinting()
                    || !mc.thePlayer.isUsingItem()
                        && !mc.thePlayer.isPotionActive(Potion.blindness)
                        && mc.gameSettings.keyBindSprint.isKeyDown());
    }

    @EventTarget(priority = -100)
    public void onRightClickDelay(RightClickDelayEvent event) {
        if (!this.active) {
            return;
        }
        if (!this.stopForward && !this.canSprint()) {
            this.active = false;
            while (this.delayTicks > 0L) {
                this.delayTicks -= 50L;
            }
            while (this.durationTicks > 0L) {
                this.durationTicks -= 50L;
            }
            return;
        }
        if (this.delayTicks > 0L) {
            this.delayTicks -= 50L;
            return;
        }
        if (this.durationTicks > 0L) {
            this.durationTicks -= 50L;
            this.stopForward = true;
            switch (this.mode.getValue()) {
                case 1:
                    mc.thePlayer.movementInput.moveForward = -1.0F;
                    break;
                case 2:
                    mc.thePlayer.setSprinting(false);
                    break;
                default:
                    mc.thePlayer.movementInput.moveForward = 0.0F;
            }
        }
        if (this.durationTicks <= 0L) {
            this.active = false;
        }
    }

    @EventTarget
    public void onSendPacket(SendPacketEvent event) {
        if (!this.isEnabled() || event.isCancelled()) {
            return;
        }
        if (event.getPacket() instanceof C02PacketUseEntity) {
            C02PacketUseEntity packet = (C02PacketUseEntity) event.getPacket();
            if (packet.getAction() == C02PacketUseEntity.Action.ATTACK
                    && !this.active
                    && this.timer.hasTimeElapsed(500L)
                    && mc.thePlayer.isSprinting()) {
                if (this.damaged.getValue() && mc.thePlayer.hurtTime == 0) {
                    return;
                }
                if (this.holdingWeapon.getValue() && !ItemUtil.isHoldingWeapon()) {
                    return;
                }
                this.timer.reset();
                float spread = this.randomize.getValue() ? RandomUtil.nextFloat(0.7F, 1.3F) : 1.0F;
                this.active = true;
                this.stopForward = false;
                this.delayTicks += (long) (this.delay.getValue() * spread);
                this.durationTicks += (long) Math.max(50.0F, this.stopDuration.getValue() * spread);
            }
        }
    }
}
