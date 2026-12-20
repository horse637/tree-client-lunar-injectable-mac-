package me.horse.port.module.impl.player;

import me.horse.port.anticheat.feature.Feature;
import me.horse.port.event.CancellablePlayerUpdateEvent;
import me.horse.port.event.EventHandler;
import me.horse.port.module.Category;
import me.horse.port.module.Module;
import me.horse.port.setting.ModeSetting;
import me.horse.port.setting.NumberSetting;
import me.horse.port.server.ServerType;
import me.horse.port.util.WorldUtil;
import me.horse.port.util.Vec2f;
import me.horse.port.util.anticheat.ServerTracker;
import me.horse.port.rotation.handler.RenderRotationTracker;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.WorldSettings;
import java.text.DecimalFormat;

public final class GameSpeedModule extends Module {
    public static GameSpeedModule INSTANCE;
    public final ModeSetting<GameSpeedMode> mode;
    public final NumberSetting multiplier;
    private float credit;
    private boolean wasMoving;
    private static final DecimalFormat FORMAT;

    static { FORMAT = new DecimalFormat("#.##"); }

    public GameSpeedModule() {
        super("Game Speed", Category.PLAYER);
        INSTANCE = this;
        mode = new ModeSetting<>(this, "Mode", GameSpeedMode.NORMAL, GameSpeedMode.values());
        multiplier = new NumberSetting(this, "Multiplier", 2.0, 0.01, 10.0, 0.01,
                () -> mode.getValue() == GameSpeedMode.HYPIXEL);
    }

    public void updateNormal() {
        float speed = multiplier.getFloat();
        if (speed > 1.0F && mode.getValue() == GameSpeedMode.NORMAL
                && !me.horse.port.anticheat.feature.Features.GAME_SPEED.isAllowed()) speed = 1.0F;
        if (!(multiplier.getMin().floatValue() < speed)) {
            speed = multiplier.getMin().floatValue();
            multiplier.setValue(speed);
        }
        if (speed > 1.0F) {
        }
        if (speed != 1.0F && mc.timer.timerSpeed == 1.0F) {
            mc.timer.tree$unscaledElapsedPartialTicks = mc.timer.elapsedPartialTicks;
            mc.timer.tree$unscaledElapsedTicks = mc.timer.elapsedTicks;
        }
        mc.timer.timerSpeed = speed;
    }


    @EventHandler public void onTick(CancellablePlayerUpdateEvent event) {
        if (event.isCancelled() || !isEnabled()) return;
        switch (mode.getValue()) {
            case NORMAL: updateNormal(); break;
            case HYPIXEL: updateHypixel(); break;
        }
    }

    @Override public void onEnable() {
        credit = 0.0F;
        wasMoving = me.horse.port.util.MovementUtil.isMoving();
    }

    @Override public void onDisable() { mc.timer.timerSpeed = 1.0F; }

    @Override public String getSuffix() {
        return mode.getValue() == GameSpeedMode.NORMAL ? FORMAT.format(multiplier.getDouble()) + "x" : mode.getValue().getName();
    }

    @Override public String getDescription() { return "Engine the speed your game runs at."; }

    public void updateHypixel() {
        boolean moving = me.horse.port.util.MovementUtil.isMoving()
                && (!mc.thePlayer.movementInput.sneak || mc.thePlayer.isPlayerSleeping());
        boolean usingBlock = false;
        if (mc.thePlayer != null && mc.gameSettings.keyBindUseItem.isKeyDown()
                && mc.playerController.getCurrentGameType() != WorldSettings.GameType.SPECTATOR) {
            if (mc.playerController.getIsHittingBlock()) usingBlock = true;
            else {
                Vec2f rotation = RenderRotationTracker.INSTANCE.rotation;
                MovingObjectPosition hit = WorldUtil.pickFromPlayer(false,
                        rotation == null ? mc.thePlayer.rotationYaw : rotation.x,
                        rotation == null ? mc.thePlayer.rotationPitch : rotation.y,
                        mc.playerController.getCurrentGameType() == WorldSettings.GameType.CREATIVE ? 5.0 : 4.5);
                usingBlock = hit != null && hit.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK;
            }
        }
        float speed = 1.0F;
        if (mc.thePlayer.onGround && !moving && credit != 2.6F && !usingBlock) {
            speed = wasMoving ? 0.45F : 0.75F;
            wasMoving = false;
            credit += 1.0F - speed;
        } else if (moving && !usingBlock && credit > 0.0F
                && (!mc.thePlayer.movementInput.sneak || mc.thePlayer.isPlayerSleeping())) {
            float spent = Math.min(credit, 0.3F);
            credit = Math.max(credit - spent, 0.0F);
            speed = spent * 3.0F + 1.0F;
        }
        if (moving) wasMoving = true;
        credit = Math.min(credit, 2.6F);
        var state = ServerTracker.INSTANCE.serverState;
        if (state == null || state.antiCheatModel == null
                || state.antiCheatModel.serverType != ServerType.HYPIXEL
                || !state.antiCheatModel.isAllChecksPassed()) return;
        if (speed != 1.0F && mc.timer.timerSpeed == 1.0F) {
            mc.timer.tree$unscaledElapsedPartialTicks = mc.timer.elapsedPartialTicks;
            mc.timer.tree$unscaledElapsedTicks = mc.timer.elapsedTicks;
        }
        mc.timer.timerSpeed = speed;
    }

    public enum GameSpeedMode implements me.horse.port.setting.ModeOption {
        NORMAL("Normal"), HYPIXEL("Hypixel");
        private final String displayName;
        GameSpeedMode(String displayName) { this.displayName = displayName; }
        public String getName() { return displayName; }
    }
}
