package me.horse.port.event;

import me.horse.port.game.rewound.RewoundGameState;

public final class RewoundGameEndedEvent extends Event {
    public final RewoundGameState state;

    public RewoundGameEndedEvent(RewoundGameState state) {
        this.state = state;
    }
}
