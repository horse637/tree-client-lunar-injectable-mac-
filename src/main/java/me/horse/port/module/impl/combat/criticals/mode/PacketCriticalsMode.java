package me.horse.port.module.impl.combat.criticals.mode;

import me.horse.port.anticheat.feature.ModuleFeature;
import me.horse.port.event.*;
import me.horse.port.module.impl.combat.antibot.AntiBotModule;
import me.horse.port.module.impl.combat.criticals.*;
import me.horse.port.util.BlockUtil;
import me.horse.port.util.DamageUtil;
import me.horse.port.util.anticheat.ServerTracker;
import net.minecraft.entity.player.EntityPlayer;
import me.horse.port.module.impl.player.AntiCheatModule;

public class PacketCriticalsMode extends CriticalsMode {
    public PacketCriticalsMode(CriticalsModule module) { super(module, "Packet"); }
    @EventHandler public void onAttack(AttackEntityEvent event) {
        if (!event.pre || !isEnabled()) return;
        if (AntiCheatModule.restrictionsEnabled) {
            var state = ServerTracker.INSTANCE.serverState;
            if (state != null && state.featureBlocker != null) {
                var blocker = state.featureBlocker;
                for (var antiCheat : blocker.antiCheats.values()) {
                    if (!antiCheat.isAllowed(me.horse.port.anticheat.feature.Features.CRITICALS_PACKET)) {
                        blocker.reportBlocked(antiCheat, me.horse.port.anticheat.feature.Features.CRITICALS_PACKET);
                        return;
                    }
                }
            }
        }
        if (module.delayTicks >= 1 || !(event.entity instanceof EntityPlayer)) return;
        EntityPlayer target = (EntityPlayer) event.entity;
        if (AntiBotModule.isBot(target.getEntityId()) || !DamageUtil.canCritical(mc.thePlayer, target)) return;
        if (BlockUtil.isColliding(mc.thePlayer.getEntityBoundingBox().offset(0.0, 0.0625, 0.0))) return;
        sendOffsets(0.0625, 0.00125);
        module.resetDelay();
    }
}
