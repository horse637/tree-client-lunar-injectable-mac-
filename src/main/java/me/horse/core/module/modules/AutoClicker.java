package me.horse.core.module.modules;

import java.util.Objects;
import me.horse.core.Core;
import me.horse.core.event.EventTarget;
import me.horse.core.event.events.LeftClickMouseEvent;
import me.horse.core.event.events.TickEvent;
import me.horse.core.module.Module;
import me.horse.core.property.properties.BooleanProperty;
import me.horse.core.property.properties.FloatProperty;
import me.horse.core.property.properties.IntProperty;
import me.horse.core.util.ItemUtil;
import me.horse.core.util.KeyBindUtil;
import me.horse.core.util.RandomUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.WorldSettings;

public class AutoClicker extends Module {
    private static final Minecraft mc = Minecraft.getMinecraft();

    private boolean clickPending = false;
    private long attackDelay = 0L;
    private boolean releaseBlockPending = false;

    private long rightDelay = 0L;
    private boolean rightPending = false;
    private float driftCps = -1.0F;
    private float driftTarget = 0.0F;

    public final IntProperty minCps = new IntProperty("min-cps", 14, 1, 25);
    public final IntProperty maxCps = new IntProperty("max-cps", 18, 1, 25);
    public final FloatProperty blockHit = new FloatProperty("block-hit", 0.0F, 0.0F, 100.0F);
    public final FloatProperty jitter = new FloatProperty("jitter", 0.0F, 0.0F, 3.0F);
    public final BooleanProperty leftClick = new BooleanProperty("left-click", true);
    public final BooleanProperty breakBlocks = new BooleanProperty("break-blocks", true);
    public final BooleanProperty weaponOnly = new BooleanProperty("weapon-only", false);
    public final BooleanProperty rightClick = new BooleanProperty("right-click", false);
    public final BooleanProperty blocksOnly = new BooleanProperty("blocks-only", false, this.rightClick::getValue);
    public final BooleanProperty randomizeSpeed = new BooleanProperty("randomize-speed", true);

    public AutoClicker() {
        super("AutoClicker", false, 0);
    }

    // randomize-speed drifts the cps around instead of rolling a fresh value every click
    private long getClickDelay() {
        float min = this.minCps.getValue();
        float max = Math.max(min, this.maxCps.getValue());
        if (!this.randomizeSpeed.getValue() || max == min) {
            return (long) (1000.0F / RandomUtil.nextFloat(min, max + 0.001F));
        }
        if (this.driftCps < min || this.driftCps > max) {
            this.driftCps = RandomUtil.nextFloat(min, max);
            this.driftTarget = RandomUtil.nextFloat(min, max);
        }
        if (Math.abs(this.driftTarget - this.driftCps) < 0.5F) {
            this.driftTarget = RandomUtil.nextFloat(min, max);
        }
        this.driftCps += (this.driftTarget - this.driftCps) * RandomUtil.nextFloat(0.1F, 0.3F);
        float cps = this.driftCps + RandomUtil.nextFloat(-0.75F, 0.75F);
        return (long) (1000.0F / MathHelper.clamp_float(cps, 1.0F, 30.0F));
    }

    private boolean isLookingAtBlock() {
        return mc.objectMouseOver != null && mc.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK;
    }

    private boolean canClick() {
        if (this.weaponOnly.getValue() && !ItemUtil.isHoldingWeapon()) {
            return false;
        }
        if (this.breakBlocks.getValue() && this.isLookingAtBlock()) {
            WorldSettings.GameType gameType = mc.playerController.getCurrentGameType();
            return gameType != WorldSettings.GameType.SURVIVAL && gameType != WorldSettings.GameType.CREATIVE;
        }
        return true;
    }

    @EventTarget
    public void onTick(TickEvent event) {
        if (this.attackDelay > 0L) {
            this.attackDelay -= 50L;
        }
        if (this.rightDelay > 0L) {
            this.rightDelay -= 50L;
        }
        if (mc.currentScreen != null) {
            this.clickPending = false;
            this.releaseBlockPending = false;
            this.rightPending = false;
            return;
        }
        if (this.clickPending) {
            this.clickPending = false;
            KeyBindUtil.updateKeyState(mc.gameSettings.keyBindAttack.getKeyCode());
        }
        if (this.releaseBlockPending || this.rightPending) {
            this.releaseBlockPending = false;
            this.rightPending = false;
            KeyBindUtil.updateKeyState(mc.gameSettings.keyBindUseItem.getKeyCode());
        }
        if (!this.isEnabled()) {
            return;
        }
        if (this.leftClick.getValue() && this.canClick() && mc.gameSettings.keyBindAttack.isKeyDown() && !mc.thePlayer.isUsingItem()) {
            while (this.attackDelay <= 0L) {
                this.clickPending = true;
                this.attackDelay += this.getClickDelay();
                KeyBindUtil.setKeyBindState(mc.gameSettings.keyBindAttack.getKeyCode(), false);
                KeyBindUtil.pressKeyOnce(mc.gameSettings.keyBindAttack.getKeyCode());
                this.applyJitter();
                if (this.blockHit.getValue() > 0.0F && ItemUtil.isHoldingSword()
                        && RandomUtil.nextFloat(0.0F, 100.0F) < this.blockHit.getValue()) {
                    this.releaseBlockPending = true;
                    KeyBindUtil.pressKeyOnce(mc.gameSettings.keyBindUseItem.getKeyCode());
                }
            }
        }
        if (this.rightClick.getValue() && mc.gameSettings.keyBindUseItem.isKeyDown() && !mc.thePlayer.isUsingItem()
                && (!this.blocksOnly.getValue() || ItemUtil.isHoldingBlock())) {
            while (this.rightDelay <= 0L) {
                this.rightPending = true;
                this.rightDelay += this.getClickDelay();
                KeyBindUtil.setKeyBindState(mc.gameSettings.keyBindUseItem.getKeyCode(), false);
                KeyBindUtil.pressKeyOnce(mc.gameSettings.keyBindUseItem.getKeyCode());
            }
        }
    }

    private void applyJitter() {
        float strength = this.jitter.getValue();
        if (strength <= 0.0F) {
            return;
        }
        mc.thePlayer.rotationYaw += RandomUtil.nextFloat(-strength, strength);
        mc.thePlayer.rotationPitch = MathHelper.clamp_float(mc.thePlayer.rotationPitch + RandomUtil.nextFloat(-strength, strength) * 0.5F, -90.0F, 90.0F);
    }

    @EventTarget(priority = -100)
    public void onLeftClick(LeftClickMouseEvent event) {
        if (!this.isEnabled() || event.isCancelled()) {
            return;
        }
        if (!this.clickPending) {
            this.attackDelay += this.getClickDelay();
        }
    }

    @Override
    public void onEnabled() {
        this.attackDelay = 0L;
        this.rightDelay = 0L;
        this.driftCps = -1.0F;
    }

    @Override
    public void verifyValue(String propertyName) {
        if (this.minCps.getName().equals(propertyName)) {
            if (this.minCps.getValue() > this.maxCps.getValue()) {
                this.maxCps.setValue(this.minCps.getValue());
            }
        } else if (this.maxCps.getName().equals(propertyName)) {
            if (this.minCps.getValue() > this.maxCps.getValue()) {
                this.minCps.setValue(this.maxCps.getValue());
            }
        }
    }

    @Override
    public String[] suffix() {
        if (Objects.equals(this.minCps.getValue(), this.maxCps.getValue())) {
            return new String[]{this.minCps.getValue().toString()};
        }
        return new String[]{String.format("%d-%d", this.minCps.getValue(), this.maxCps.getValue())};
    }
}
