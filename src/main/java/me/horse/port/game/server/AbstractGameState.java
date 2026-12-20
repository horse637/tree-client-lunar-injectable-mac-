package me.horse.port.game.server;

import me.horse.port.util.MinecraftInstance;
import me.horse.port.util.Timer;

public abstract class AbstractGameState<G extends AbstractGameState<G, T>, T extends Enum<T> & ServerGame<G, T>> implements MinecraftInstance {
    public final T game;
    public Timer createdTimer;
    public Object field12;
    protected AbstractGameState(T game) { this.game = java.util.Objects.requireNonNull(game); createdTimer = new Timer(); }
}
