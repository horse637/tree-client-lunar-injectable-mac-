package me.horse.port.event;

public final class HypixelGameStartedEvent extends Event {
    public me.horse.port.hypixel.HypixelGameState state;

    public HypixelGameStartedEvent(me.horse.port.hypixel.HypixelGameState state) {
        this.state = state;
    }
}
