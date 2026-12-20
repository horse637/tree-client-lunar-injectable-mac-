package me.horse.port.game.server;
import me.horse.port.event.Listener;
import me.horse.port.server.ServerType;
import me.horse.port.util.MinecraftInstance;
public abstract class AbstractGameTracker<G extends AbstractGameState<G,T>, T extends Enum<T> & ServerGame<G,T>> implements Listener, MinecraftInstance {
    public final ServerType server;
    public G state;
    protected AbstractGameTracker(ServerType server, G state) { this.server = server; this.state = state; }
}
