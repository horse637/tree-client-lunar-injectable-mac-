package me.horse.port.hypixel.game;
import me.horse.port.module.impl.exploit.playerdetect.hypixel.nick.NickedPlayer;
import java.util.Set;
public final class GamePlayer {
    public final Set<NickedPlayer> eliminatedPlayers;
    public final boolean teamEliminated;
    public Object field12;
    public GamePlayer(Set<NickedPlayer> players, boolean killed) {
        eliminatedPlayers = players;
        teamEliminated = killed;
    }
}
