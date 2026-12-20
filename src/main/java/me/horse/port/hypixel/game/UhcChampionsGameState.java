package me.horse.port.hypixel.game;
import me.horse.port.hypixel.HypixelGame;
import me.horse.port.hypixel.HypixelGameState;
public final class UhcChampionsGameState extends HypixelGameState {
    public UhcChampionsGameState() { super(HypixelGame.UHC_CHAMPIONS); }
    @Override public Integer getAdditionalData() { java.util.Objects.requireNonNull(mc.theWorld); return 256; }
}
