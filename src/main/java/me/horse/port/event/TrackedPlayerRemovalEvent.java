package me.horse.port.event;

public final class TrackedPlayerRemovalEvent extends Event {
    public final me.horse.port.util.anticheat.player.TabPlayer player;

    public TrackedPlayerRemovalEvent(me.horse.port.util.anticheat.player.TabPlayer player) {
        this.player = player;
    }
}
