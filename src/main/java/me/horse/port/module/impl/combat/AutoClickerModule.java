package me.horse.port.module.impl.combat;

import me.horse.port.Engine;
import me.horse.port.bind.Bind;
import me.horse.port.bind.BindMode;
import me.horse.port.bind.MouseKey;
import me.horse.port.event.AttackInputStageEvent;
import me.horse.port.event.EventHandler;
import me.horse.port.event.IngameActionEvent;
import me.horse.port.event.ScreenMouseClickEvent;
import me.horse.port.logging.LogLevel;
import me.horse.port.logging.Logger;
import me.horse.port.module.Category;
import me.horse.port.module.Module;
import me.horse.port.module.impl.combat.autoblock.AutoBlockMode;
import me.horse.port.module.impl.combat.autoblock.AutoBlockModule;
import me.horse.port.module.impl.combat.autoblock.mode.PredictiveAutoBlockMode;
import me.horse.port.module.impl.combat.displacement.DisplacementModule;
import me.horse.port.module.util.CpsCounter;
import me.horse.port.module.util.CpsSettings;
import me.horse.port.setting.BooleanSetting;
import me.horse.port.setting.ExpandSetting;
import me.horse.port.setting.KeybindSetting;
import me.horse.port.util.MinecraftInstance;
import me.horse.port.util.RandomUtil;
import me.horse.port.util.WorldUtil;
import me.horse.port.util.anticheat.ServerTracker;
import me.horse.port.util.anticheat.entity.TrackedLivingEntity;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import org.lwjgl.input.Mouse;

public final class AutoClickerModule extends Module implements MinecraftInstance {
    public static AutoClickerModule INSTANCE;
    public final CpsSettings cps;
    public final ExpandSetting disableOn;
    public final BooleanSetting disableOnBreakingBlock;
    public final BooleanSetting disableOnBlockingSword;
    public final BooleanSetting disableOnNoWeapon;
    public final ExpandSetting inventory;
    public final BooleanSetting inventoryEnabled;
    public final BooleanSetting inventoryCpsOverride;
    public final ExpandSetting triggerBot;
    public final BooleanSetting triggerBotEnabled;
    public final ExpandSetting triggerBotTargets;
    public final BooleanSetting triggerBotTargetsPlayers;
    public final BooleanSetting triggerBotTargetsTeammates;
    public final BooleanSetting triggerBotTargetsInvisibles;
    public final KeybindSetting holdBind;
    private int lastSlot;
    public boolean handlingMouseInput;

    public AutoClickerModule() {
        super("Auto Clicker", Category.COMBAT);
        INSTANCE = this;
        lastSlot = -1;
        cps = new CpsSettings(this, 8, 16);
        disableOn = new ExpandSetting(this, "Disable on");
        disableOnBreakingBlock = new BooleanSetting(disableOn, "Breaking block", true);
        disableOnBlockingSword = new BooleanSetting(disableOn, "Blocking sword", false);
        disableOnNoWeapon = new BooleanSetting(disableOn, "No weapon", true);
        inventory = new ExpandSetting(this, "Inventory");
        inventory.setDescription("Allows Auto Clicker to work in inventories");
        inventoryEnabled = new BooleanSetting(inventory, "Enabled", true, "Yes", "No");
        inventory.enabledPredicate = () -> this.inventoryEnabled.isEnabled();
        inventoryEnabled.setDescription("Allows Auto Clicker to work in inventories");
        inventoryCpsOverride = new BooleanSetting(inventory, "CPS override", true);
        inventoryCpsOverride.setDescription("Override CPS if your mouse moves over to another slot");
        triggerBot = new ExpandSetting(this, "Trigger Bot");
        triggerBot.setDescription("Automatically clicks when looking at an entity.");
        triggerBotEnabled = new BooleanSetting(triggerBot, "Enabled", false, "Yes", "No");
        triggerBot.enabledPredicate = () -> this.triggerBotEnabled.isEnabled();
        triggerBotTargets = new ExpandSetting(triggerBot, "Targets");
        triggerBotTargetsPlayers = new BooleanSetting(triggerBotTargets, "Players", true);
        triggerBotTargetsTeammates = new BooleanSetting(triggerBotTargets, "Teammates", false);
        triggerBotTargetsInvisibles = new BooleanSetting(triggerBotTargets, "Invisibles", true);
        Bind bind = Engine.INSTANCE.bindManager.register(
                "module.autoclicker.holdbind", mode -> { }, "Auto Clicker Hold Bind");
        bind.addKey(new MouseKey(0));
        holdBind = new KeybindSetting(this, "Hold Bind", bind);
    }

    @EventHandler(priority = 49)
    public void onUseItemTick(IngameActionEvent event) {
        if (!isEnabled()) return;
        ItemStack stack = mc.thePlayer.getItemInUse();
        if (stack == null || stack.getItemUseAction() != EnumAction.BLOCK) return;
        var autoBlock = AutoBlockModule.INSTANCE;
        if (autoBlock.isEnabled()) {
            AutoBlockMode mode = autoBlock.mode.getValue();
            if (mode instanceof PredictiveAutoBlockMode && ((PredictiveAutoBlockMode) mode).isBlockingClick()) return;
        }
        if (disableOnBlockingSword.isEnabled()) return;
        if (cps.clickDelay == -1) cps.rollClickDelay();
        if (!Engine.cpsCounter.canClick(cps.clickDelay, CpsCounter.Button.LEFT, 0)) return;
        if (canClick()) {
            Engine.mouseClickHelper.right.disabled = true;
            mc.rightClickDelayTimer = 0;
        }
    }

    @EventHandler
    public void onMouseInput(ScreenMouseClickEvent event) {
        if (!isEnabled() || handlingMouseInput) return;
        if (!(mc.currentScreen instanceof GuiContainer container) || !inventoryEnabled.isEnabled()) return;
        if (event.mouseButton == 0 && event.inputAction == BindMode.RELEASED) {
            lastSlot = -1;
            return;
        }
        if (!Mouse.isCreated() || Mouse.getButtonCount() < 1 || !Mouse.isButtonDown(0)) return;
        boolean initialPress = event.mouseButton == 0 && event.inputAction == BindMode.PRESSED;
        if (initialPress) lastSlot = -1;
        int hoveredSlot = getSlotAtMouse(container);
        if (hoveredSlot == -1 || hoveredSlot == lastSlot) return;
        boolean due = Engine.cpsCounter.canClick(cps);
        boolean override = inventoryCpsOverride.isEnabled();
        if (!due && !override) {
            if (initialPress) lastSlot = hoveredSlot;
            return;
        }
        lastSlot = hoveredSlot;
        Engine.cpsCounter.recordClick();
        event.cancelled = true;
        handlingMouseInput = true;
        int oldButton = me.horse.port.mc.Mc.mouseButton();
        boolean oldState = me.horse.port.mc.Mc.mouseState();
        me.horse.port.mc.Mc.setMouseEvent(0, true);
        try {
            mc.currentScreen.handleMouseInput();
        } catch (Exception exception) {
            Logger.log(LogLevel.ERROR, true, "Auto Clicker handle mouse input: {}", exception);
        } finally {
            handlingMouseInput = false;
            me.horse.port.mc.Mc.setMouseEvent(oldButton, oldState);
        }
    }

    private int getSlotAtMouse(GuiContainer container) {
        int mouseX = Mouse.getEventX() * container.width / mc.displayWidth - container.guiLeft;
        int mouseY = container.height - Mouse.getEventY() * container.height / mc.displayHeight - 1 - container.guiTop;
        for (Slot slot : container.inventorySlots.inventorySlots) {
            if (slot.xDisplayPosition - 1 <= mouseX && slot.xDisplayPosition + 17 > mouseX
                    && slot.yDisplayPosition - 1 <= mouseY && slot.yDisplayPosition + 17 > mouseY) {
                return slot.slotNumber;
            }
        }
        return -1;
    }

    @EventHandler(priority = 100)
    public void onAttackTick(AttackInputStageEvent event) {
        if (event.isCancelled() || !isEnabled()) return;
        if (!canClick()) return;
        var left = Engine.mouseClickHelper.left;
        if (left.disabled) return;
        if (cps.clickDelay == -1) cps.rollClickDelay();
        if (!Engine.cpsCounter.canClick(cps.clickDelay, CpsCounter.Button.LEFT, 0)) return;
        if (DisplacementModule.INSTANCE.tryDisplaceTarget()) return;
        int choices = mc.objectMouseOver != null && mc.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.ENTITY
                ? 1 : 3;
        int swingDelay = RandomUtil.RANDOM.nextInt(choices);
        left.clicks = 1;
        left.down = Boolean.TRUE;
        left.holdTicks = swingDelay;
        Engine.cpsCounter.recordClick();
    }

    @Override
    public void onEnable() {
        lastSlot = -1;
    }

    public boolean canClick() {
        if (mc.currentScreen != null) return false;
        if (Engine.inventoryStateTracker.open) return false;
        if (disableOnBreakingBlock.isEnabled() && mc.playerController.getIsHittingBlock()) return false;
        if (disableOnNoWeapon.isEnabled() && !WorldUtil.isHoldingWeapon()) return false;
        if (!ServerTracker.INSTANCE.hasSwingCooldownElapsed()) return false;
        var game = Engine.gameStateTracker.state;
        if ((game.game.flags & 2) != 0 || (Engine.rewoundGameTracker.state.game.flags & 2) != 0) return false;
        if (triggerBotEnabled.isEnabled() && mc.objectMouseOver != null
                && mc.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.ENTITY) {
            var entity = ServerTracker.INSTANCE.entityTracker.get(mc.objectMouseOver.entityHit);
            if (entity instanceof TrackedLivingEntity) {
                boolean players = triggerBotTargetsPlayers.isEnabled();
                boolean teammates = triggerBotTargetsTeammates.isEnabled();
                boolean invisibles = triggerBotTargetsInvisibles.isEnabled();
                int mask = (players ? 2 : 0) | (teammates ? 0x20 : 0) | (invisibles ? 0x40 : 0) | 0x400;
                if (entity.matches(mask) || ((TrackedLivingEntity) entity).matchesType(mask)) return true;
            }
        }
        return holdBind.isDown();
    }
}
