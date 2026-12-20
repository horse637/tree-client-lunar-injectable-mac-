package me.horse.port.module.impl.movement.noslowdown;

import me.horse.port.Engine;
import me.horse.port.anticheat.feature.Feature;
import me.horse.port.event.*;
import me.horse.port.game.packet.PacketBatch;
import me.horse.port.game.packet.PacketHoldHandle;
import me.horse.port.server.ServerType;
import me.horse.port.service.util.ServiceUtil;
import me.horse.port.setting.BooleanSetting;
import me.horse.port.util.RandomUtil;
import me.horse.port.util.Timer;
import me.horse.port.util.WorldUtil;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.util.MovingObjectPosition;
import me.horse.port.module.impl.player.nofall.NoFallModule;
import me.horse.port.game.player.InventoryStateTracker;

public final class HypixelNoSlowMode extends NoSlowMode {
    public static HypixelNoSlowMode INSTANCE;
    public final BooleanSetting delayJump;
    public final Timer movementTimer;
    public final PacketHoldHandle outboundHold;
    public final PacketBatch outboundBatch;
    public int blockingTicks;
    public int swapCountdown;
    public int specialCountdown;
    public boolean blocking;
    public boolean releasePending;
    public boolean updatePending;
    public boolean specialSwap;
    public boolean active;
    public boolean delayedJump;

    public HypixelNoSlowMode(NoSlowdownModule module, Feature feature) {
        super(module, "Hypixel", feature);
        INSTANCE = this;
        movementTimer = new Timer(0L);
        outboundHold = new PacketHoldHandle(Engine.outboundPacketQueue);
        outboundBatch = new PacketBatch(Engine.outboundPacketQueue);
        delayJump = new BooleanSetting(module, "Delay jump", true,
                () -> module.mode.getValue() != this);
        delayJump.setDescription("Delays your jumps while blocking so that you always sprint jump.");
    }

    @EventHandler(priority = 74)
    public void onControllerUpdate(IngameActionEvent event) {
        if (!isActive()) return;
        blocking = false;
        if (!event.suppressActions && mc.thePlayer.ridingEntity == null
                && !InventoryStateTracker.isInServersideGui()
                && module.getItemType(true) == NoSlowItemType.SWORD
                && (NoFallModule.INSTANCE.water.placement == null || !NoFallModule.INSTANCE.water.isActive())
                && Engine.mouseClickHelper.right.isClicked(false)) {
            updateBlocking();
            return;
        }
        updatePending = false;
        blocking = false;
        blockingTicks = 0;
        active = false;
        specialSwap = false;
        clearOrphanedNoSlowSpoof(false);
        outboundHold.release();
        synchronized (outboundBatch.holds) {
            while (!outboundBatch.holds.isEmpty()) outboundBatch.queue.removeHold(me.horse.port.mc.Mc.removeFirst(outboundBatch.holds));
        }
    }

    private void clearOrphanedNoSlowSpoof(boolean force) {
        if (Engine.slotSpoofer == null || !Engine.slotSpoofer.active || !Engine.slotSpoofer.field17 || Engine.slotSpoofer.renderSpoofed) return;
        if (NoFallModule.INSTANCE != null && NoFallModule.INSTANCE.water != null && NoFallModule.INSTANCE.water.isActive()) return;
        if (force || mc.thePlayer == null || module.getItemType(true) != NoSlowItemType.SWORD) {
            Engine.slotSpoofer.field17 = false;
            Engine.slotSpoofer.active = false;
        }
    }

    @EventHandler
    public void onUserInput(UserInputVerificationEvent event) {
        if (isActive()) active = false;
    }

    @EventHandler
    public void onMotion(MotionEvent event) {
        if (isActive() && !event.pre) releasePending = false;
    }

    @EventHandler
    public void onPostMotion(PostInputEvent event) {
        if (!isActive() || !releasePending) return;
        outboundHold.release();
        synchronized (outboundBatch.holds) {
            while (!outboundBatch.holds.isEmpty()) outboundBatch.queue.removeHold(me.horse.port.mc.Mc.removeFirst(outboundBatch.holds));
        }
    }

    @EventHandler
    public void onPostUpdate(GameLoopEvent event) {
        if (!isActive() || event.preScheduled || !active || !movementTimer.hasElapsed(50L)) return;
        synchronized (outboundBatch.holds) {
            if (!outboundBatch.holds.isEmpty()) outboundBatch.queue.removeHold(me.horse.port.mc.Mc.removeFirst(outboundBatch.holds));
        }
    }

    @EventHandler
    public void onUpdate(ControllerUpdatePhaseEvent event) {
        if (!isActive() || !event.pre) return;
        if (updatePending) {
            if (mc.thePlayer == null) {
                if (!active) resetState();
                return;
            }
            boolean swap = --swapCountdown < 1;
            if (swap) swapCountdown = RandomUtil.nextInt(RandomUtil.RANDOM, 3, 6);
            if (--specialCountdown < 1) {
                specialSwap = true;
                specialCountdown = RandomUtil.nextInt(RandomUtil.RANDOM, 5, 9);
            } else if (!swap) {
                updatePending = false;
                return;
            }
            if (ServiceUtil.isActiveModel(ServerType.HYPIXEL) && swapSlot()) {
                Engine.mouseClickHelper.left.disabled = true;
                Engine.mouseClickHelper.field4ClickOverride.disabled = true;
                outboundHold.acquire(outboundHold.field16);
            }
            updatePending = false;
        } else if (!active) {
            resetState();
        }
    }

    @EventHandler
    public void onPacketSend(LowLevelPacketSendEvent event) {
        if (isActive() && event.packet instanceof C03PacketPlayer) movementTimer.reset();
    }

    @EventHandler(priority = 2)
    public void onMovementInput(MovementInputEvent event) {
        if (!isActive()) return;
        if (delayedJump) {
            mc.thePlayer.jumpTicks = 0;
            event.jump = true;
            delayedJump = false;
        } else if (event.jump && blocking && mc.thePlayer.isUsingItem()
                && delayJump.isEnabled() && !mc.thePlayer.capabilities.isFlying) {
            event.jump = false;
            delayedJump = true;
        }
    }

    @EventHandler
    public void applyUseDuration(ItemUseDurationEvent event) {
        if (isActive() && blocking && module.getItemType(true) == NoSlowItemType.SWORD) event.useDuration = 72000;
    }

    public static Boolean isDifferentSlot(int slot) {
        if (slot == me.horse.port.mc.Mc.heldSlot(mc.thePlayer.inventory)) return false;
        net.minecraft.item.ItemStack stack = mc.thePlayer.inventory.mainInventory[slot];
        return stack == null || !stack.hasTagCompound();
    }

    @Override
    public void onDisable() {
        updatePending = false;
        blocking = false;
        blockingTicks = 0;
        active = false;
        specialSwap = false;
        clearOrphanedNoSlowSpoof(true);
        outboundHold.release();
        synchronized (outboundBatch.holds) {
            while (!outboundBatch.holds.isEmpty()) outboundBatch.queue.removeHold(me.horse.port.mc.Mc.removeFirst(outboundBatch.holds));
        }
        delayedJump = false;
    }

    @EventHandler(priority = 11)
    public void onUseItem(IngameActionEvent event) {
        if (isActive() && active && module.getItemType(true) == NoSlowItemType.SWORD && mc.objectMouseOver != null
                && mc.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) WorldUtil.clearMouseOver();
    }

    @Override
    public void onEnable() {
        swapCountdown = RandomUtil.nextInt(RandomUtil.RANDOM, 3, 6);
        specialCountdown = RandomUtil.nextInt(RandomUtil.RANDOM, 5, 9);
    }

    @Override
    public boolean removesSlowdown() {
        return false;
    }

    @Override
    public boolean isBlocking() {
        return blocking;
    }

    public void updateBlocking() {
        active = true;
        if (mc.thePlayer != null && !mc.playerController.isHittingBlock && WorldUtil.canInteract()) {
            blockingTicks++;
            var use = Engine.mouseClickHelper.right;
            blocking = use.isClicked(false);
            if (blockingTicks == 1) {
                if (blocking) {
                    use.clicks = Integer.valueOf(1);
                    use.down = Boolean.TRUE;
                }
                Engine.slotSpoofer.field17 = false;
                Engine.slotSpoofer.active = false;
                updatePending = true;
                releasePending = true;
            } else {
                if (Engine.slotSpoofer.active) {
                    mc.rightClickDelayTimer = 1;
                    if (specialSwap) use.disabled = true;
                } else {
                    use.disabled = true;
                }
                outboundHold.acquire(outboundHold.field16);
                blockingTicks = 0;
                specialSwap = false;
            }
            return;
        }
        updatePending = false;
        blocking = false;
        blockingTicks = 0;
        active = false;
        specialSwap = false;
        clearOrphanedNoSlowSpoof(false);
        outboundHold.release();
        synchronized (outboundBatch.holds) {
            while (!outboundBatch.holds.isEmpty()) outboundBatch.queue.removeHold(me.horse.port.mc.Mc.removeFirst(outboundBatch.holds));
        }
    }

    public boolean swapSlot() {
        if (Engine.slotSpoofer.active) return false;
        int start = RandomUtil.nextInt(RandomUtil.RANDOM, 0, 9);
        Integer slot = WorldUtil.findHotbarSlot(start,
                candidate -> isDifferentSlot(candidate));
        if (slot == null) return false;
        Engine.slotSpoofer.slot = slot;
        Engine.slotSpoofer.active = true;
        Engine.slotSpoofer.field8 = Engine.slotSpoofer.field12;
        Engine.slotSpoofer.field17 = true;
        Engine.slotSpoofer.renderSpoofed = false;
        return true;
    }

    public void resetState() {
        updatePending = false;
        blocking = false;
        blockingTicks = 0;
        active = false;
        specialSwap = false;
        clearOrphanedNoSlowSpoof(false);
        outboundHold.release();
        synchronized (outboundBatch.holds) {
            while (!outboundBatch.holds.isEmpty()) outboundBatch.queue.removeHold(me.horse.port.mc.Mc.removeFirst(outboundBatch.holds));
        }
    }

    @EventHandler(priority = -1)
    public void onPacketReceive(DirectionalPacketEvent event) {
        if (!event.isCancelled() && isActive() && event.outgoing && blocking && event.packet instanceof C03PacketPlayer
                && ServiceUtil.isActiveModel(ServerType.HYPIXEL)) {
            outboundBatch.addHold();
        }
    }
}
