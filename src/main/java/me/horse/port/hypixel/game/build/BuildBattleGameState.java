package me.horse.port.hypixel.game.build;

import java.util.concurrent.CompletableFuture;
import me.horse.port.Engine;
import me.horse.port.hypixel.HypixelGame;
import me.horse.port.hypixel.HypixelGameState;
import me.horse.port.hypixel.game.LocrawResponse;
import me.horse.port.server.ServerType;
import me.horse.port.util.anticheat.ServerTracker;

public final class BuildBattleGameState
extends HypixelGameState {
    public BuildBattleGameState() {
        super(HypixelGame.BUILD_BATTLE);
    }

    public void acceptLocation(LocrawResponse location) {
        if ("BUILD_BATTLE_SPEED_BUILDERS".equals(location.mode)) {
            mc.addScheduledTask(() -> this.current(HypixelGame.SPEED_BUILDERS.stateFactory.create()));
        }
    }

    public HypixelGameState locate() {
        CompletableFuture future;
        if (this.locraw != null) {
            future = CompletableFuture.completedFuture(this.locraw);
        } else if (this.locrawFuture != null) {
            future = this.locrawFuture;
        } else {
            if (ServerTracker.INSTANCE.serverState == null || ServerTracker.INSTANCE.serverState.antiCheatModel == null || ServerTracker.INSTANCE.serverState.antiCheatModel.serverType != ServerType.HYPIXEL) {
                throw new IllegalStateException("Unable to locate because we are not on Hypixel!");
            }
            Engine.chatMessageSender.sendMessage("/locraw", false);
            future = this.locrawFuture = new CompletableFuture();
        }
        future.thenAccept(location -> this.acceptLocation((LocrawResponse)location));
        return super.locate();
    }
}
