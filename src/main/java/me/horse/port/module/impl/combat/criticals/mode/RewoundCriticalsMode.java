package me.horse.port.module.impl.combat.criticals.mode;

import me.horse.port.anticheat.feature.Features;
import me.horse.port.event.AttackEntityEvent;
import me.horse.port.event.CancellablePlayerUpdateEvent;
import me.horse.port.event.EventHandler;
import me.horse.port.event.MotionEvent;
import me.horse.port.event.WorldResetEvent;
import me.horse.port.module.impl.combat.criticals.CriticalsMode;
import me.horse.port.module.impl.combat.criticals.CriticalsModule;
import me.horse.port.module.impl.movement.speed.SpeedModule;
import me.horse.port.module.impl.player.breaker.BreakerModule;
import me.horse.port.util.DamageUtil;

public final class RewoundCriticalsMode extends CriticalsMode {
    public static RewoundCriticalsMode INSTANCE;
    public boolean offsetApplied;
    public boolean jumped;
    public double serverFallDistance;
    public double lastServerY;

    public RewoundCriticalsMode(CriticalsModule module) {
        super(module, "Rewound");
        INSTANCE = this;
    }

    @EventHandler
    public void onAttack(AttackEntityEvent event) {
        if (!event.pre || !isEnabled() || !Features.CRITICALS_REWOUND.isAllowed()) return;
        if (!mc.thePlayer.tree$lastReportedOnGround && serverFallDistance > 0.0D
                && DamageUtil.canCritical(mc.thePlayer, event.entity)) {
            mc.thePlayer.onCriticalHit(event.entity);
        }
    }

    @EventHandler
    public void onUpdate(CancellablePlayerUpdateEvent event) {
        if (event.isCancelled() || !isEnabled()) return;
        jumped = false;
    }

    @EventHandler
    public void onWorldReset(WorldResetEvent event) {
        if (!isEnabled()) return;
        offsetApplied = false;
        serverFallDistance = 0.0D;
        lastServerY = 0.0D;
    }

    @EventHandler(priority = -10)
    public void onMotion(MotionEvent event) {
        if (!isEnabled() || !event.pre || !Features.CRITICALS_REWOUND.isAllowed()) return;
        if (SpeedModule.INSTANCE != null && SpeedModule.INSTANCE.isEnabled()) return;
        double serverY = mc.thePlayer.lastReportedPosY;
        if (mc.thePlayer.tree$lastReportedOnGround || mc.thePlayer.inWater || mc.thePlayer.isOnLadder() || mc.thePlayer.isInWeb) {
            serverFallDistance = 0.0D;
        } else if (lastServerY > serverY) {
            serverFallDistance += lastServerY - serverY;
        }
        lastServerY = serverY;
        boolean breakingBlock = mc.playerController != null && mc.playerController.getIsHittingBlock()
                || BreakerModule.INSTANCE != null && BreakerModule.INSTANCE.isEnabled() && BreakerModule.INSTANCE.hasTarget();
        if (jumped || breakingBlock) {
            offsetApplied = false;
            return;
        }
        double predictedFall = serverY - event.y + serverFallDistance;
        boolean ground = predictedFall >= 3.0D;
        boolean applied = mc.thePlayer.onGround && !offsetApplied && (serverFallDistance <= 0.0D || predictedFall >= 3.0D);
        if (applied) event.y += 0.0301D;
        offsetApplied = applied;
        event.onGround = ground;
    }
}
