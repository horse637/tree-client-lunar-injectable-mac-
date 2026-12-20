package me.horse.port.event;

public final class HypixelMapEvent extends Event {
    public me.horse.port.hypixel.HypixelGameState state;
    public String map;

    public HypixelMapEvent(me.horse.port.hypixel.HypixelGameState state, String map) {
        this.state = state;
        this.map = map;
    }
}
