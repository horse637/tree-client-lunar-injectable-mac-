package me.horse.port.module.impl.combat.antifireball;

import me.horse.port.Engine;
import me.horse.port.event.AttackInputStageEvent;
import me.horse.port.event.EventHandler;
import me.horse.port.event.IngameActionEvent;
import me.horse.port.event.UserInputVerificationEvent;
import me.horse.port.game.player.InventoryStateTracker;
import me.horse.port.hypixel.HypixelGame;
import me.horse.port.module.Category;
import me.horse.port.module.Module;
import me.horse.port.module.impl.movement.scaffold.ScaffoldModule;
import me.horse.port.rotation.InstantRotationModel;
import me.horse.port.rotation.handler.RotationHandler;
import me.horse.port.server.ServerType;
import me.horse.port.util.RotationUtil;
import me.horse.port.util.Vec2f;
import me.horse.port.util.anticheat.ServerTracker;
import net.minecraft.util.MovingObjectPosition;

public final class AntiFireballModule extends Module {
    public static AntiFireballModule INSTANCE;
    final AntiFireballSettings settings;
    FireballInterceptSolver solver;

    public AntiFireballModule() {
        super("Anti Fireball", Category.COMBAT);
        INSTANCE = this;
        settings = new AntiFireballSettings(this);
    }

    private boolean unavailable() {
        var blocker = ServerTracker.INSTANCE.serverState;
        if (blocker != null && blocker.antiCheatModel != null
                && blocker.antiCheatModel.serverType == ServerType.HYPIXEL) {
            var game = Engine.gameStateTracker.state;
            if (game.game != HypixelGame.BED_WARS
                    || game.isSpecialState() != 0 || game.isSpectator()
                    || game.lobby == null
                    || game.lobby.booleanValue()
                    || game.startTimer == null
                    || game.ended) return true;
        }
        if (ScaffoldModule.INSTANCE.isEnabled()
                && ScaffoldModule.INSTANCE.placeReady) return true;
        return mc.thePlayer == null || mc.thePlayer.getHealth() <= 0.0F
                || InventoryStateTracker.isInServersideGui()
                || ServerTracker.INSTANCE.attackedEntity != null
                || ServerTracker.INSTANCE.usedItemSinceMovement
                || ServerTracker.INSTANCE.dugSinceMovement;
    }

    @EventHandler(priority = 52)
    public void onGameLoop(IngameActionEvent event) {
        if (!isEnabled() || event.suppressActions || unavailable()) return;
        FireballAim target = solver.target;
        if (target == null) return;
        Vec2f angles = target.aim.angles();
        RotationHandler.rotate(InstantRotationModel.INSTANCE, angles.x, angles.y);
        if (target != solver.target) return;
        mc.pointedEntity = target.fireball.entity;
        mc.objectMouseOver = new MovingObjectPosition(target.fireball.entity, target.aim.hitVec());
        ServerTracker.INSTANCE.mouseOverOverridden = true;
    }

    @EventHandler(priority = 80)
    public void onTick(AttackInputStageEvent event) {
        if (event.isCancelled() || !isEnabled()) return;
        if (unavailable() || mc.thePlayer.isUsingItem()) {
            solver.target = null;
            return;
        }
        FireballAim target = solver.target;
        if (ServerTracker.INSTANCE.usedItemSinceMovement
                || Engine.mouseClickHelper.left.disabled
                || target == null || !Engine.cpsCounter.canClick(settings.cps)) return;
        RotationUtil.forceMouseOverEntity(target.fireball.entity);
        Engine.mouseClickHelper.left.clicks = 1;
        Engine.mouseClickHelper.left.down = Boolean.TRUE;
        Engine.mouseClickHelper.left.holdTicks = 0;
        Engine.cpsCounter.recordClick();
    }

    @EventHandler(priority = 1)
    public void onControllerUpdate(UserInputVerificationEvent event) {
        if (!isEnabled()) return;
        if (unavailable()) {
            solver.target = null;
            return;
        }
        solver.update();
        if (solver.target != null) event.inputRequested = true;
    }

    @Override public void onEnable() {
        solver = new FireballInterceptSolver(this);
    }

    @Override public void onDisable() {
        solver = null;
    }

    @Override public String getDescription() {
        return "Detects and automatically knocks away any nearby fireballs.";
    }
}
