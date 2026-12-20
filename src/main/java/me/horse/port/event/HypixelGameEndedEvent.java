package me.horse.port.event;

public final class HypixelGameEndedEvent extends Event {
    public me.horse.port.hypixel.HypixelGameState state;

    public HypixelGameEndedEvent(me.horse.port.hypixel.HypixelGameState state) {
        this.state = state;
    }
}
