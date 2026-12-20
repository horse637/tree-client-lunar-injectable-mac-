package me.horse.port.module.impl.movement.noslowdown;

import me.horse.port.Engine;
import me.horse.port.anticheat.feature.Feature;
import me.horse.port.event.EventHandler;
import me.horse.port.event.IngameActionEvent;
import me.horse.port.event.ItemSlowdownEvent;
import me.horse.port.event.MotionEvent;
import me.horse.port.game.packet.PacketHold;
import me.horse.port.game.packet.HeldPacketQueue;
import me.horse.port.game.player.InventoryStateTracker;

public final class NcpNoSlowMode extends NoSlowMode {
    public static NcpNoSlowMode INSTANCE;
    public PacketHold hold;

    public NcpNoSlowMode(NoSlowdownModule module, Feature feature) {
        super(module, "NCP", feature);
        INSTANCE = this;
    }

    @EventHandler(priority = 72)
    public void onControllerUpdate(IngameActionEvent event) {
        if (!isActive() || event.suppressActions || mc.thePlayer.ridingEntity != null) return;
        if (InventoryStateTracker.isInServersideGui()) return;
        if (module.getItemType(false) != NoSlowItemType.SWORD) return;
        if (!Engine.mouseClickHelper.right.isClicked(false)) return;
        beginHold();
        if (mc.thePlayer.isUsingItem()) mc.playerController.onStoppedUsingItem(mc.thePlayer);
        mc.rightClickDelayTimer = 0;
    }

    @EventHandler
    public void onMotion(MotionEvent event) {
        if (isActive() && !event.pre) releaseHold();
    }

    @EventHandler
    public void onItemSlowdown(ItemSlowdownEvent event) {
        if (!isActive()) return;
        event.apply = false;
        event.allowSprinting = true;
        event.ignoreSneakForSprint = true;
    }

    @Override
    public void onDisable() {
        releaseHold();
    }

    @Override
    public boolean removesSlowdown() {
        return false;
    }

    @Override
    public boolean isBlocking() {
        return false;
    }

    public void beginHold() {
        if (hold != null) return;
        HeldPacketQueue<?> queue = Engine.outboundPacketQueue;
        synchronized (queue.lock) {
            long sequence = queue.updateOldestHoldTime();
            hold = new PacketHold(packet -> packet != null
                    && (packet.getClass() == net.minecraft.network.play.client.C0APacketAnimation.class
                    || packet.getClass() == net.minecraft.network.play.client.C08PacketPlayerBlockPlacement.class
                    || packet.getClass() == net.minecraft.network.play.client.C02PacketUseEntity.class), sequence, false);
            queue.holds.add(hold);
        }
    }

    public void releaseHold() {
        if (hold != null) {
            Engine.outboundPacketQueue.removeHold(hold);
            hold = null;
        }
    }
}
