package me.horse.port.hypixel.game;
import me.horse.port.Engine;
import me.horse.port.event.HypixelGameStartedEvent;
import me.horse.port.hypixel.HypixelGame;
import me.horse.port.hypixel.HypixelGameState;
import me.horse.port.util.Timer;
public final class MegaWallsGameState extends HypixelGameState implements TeamGame {
    public boolean bossBarSpawned;
    public Object field48;
    public MegaWallsGameState() { super(HypixelGame.MEGA_WALLS); }
    @Override public void onBossBarSpawn() { bossBarSpawned = true; }
    @Override public void onGameServer() {
        if (!bossBarSpawned) {
            HypixelGameState previous = Engine.gameStateTracker.previousTrackedState;
            if (previous instanceof MegaWallsGameState) {
                if (previous.ended) Engine.gameStateTracker.previousTrackedState = null;
                else Engine.gameStateTracker.state = previous;
            }
            if (startTimer == null) {
                startTimer = new Timer();
            }
        }
        super.onGameServer();
    }

}
