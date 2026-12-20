package me.horse.event.impl;

import me.horse.event.Event;
import me.horse.event.Stage;
import net.minecraft.client.entity.EntityPlayerSP;

// PRE = before the player moves, POST = after moving but before the C03 goes out
public final class UpdateEvent extends Event {
    private final Stage stage;
    private final EntityPlayerSP player;

    public UpdateEvent(Stage stage, EntityPlayerSP player) {
        this.stage = stage;
        this.player = player;
    }

    public Stage getStage() {
        return stage;
    }

    public boolean isPre() {
        return stage.isPre();
    }

    public EntityPlayerSP getPlayer() {
        return player;
    }
}
