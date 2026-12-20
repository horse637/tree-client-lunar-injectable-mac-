package me.horse.port.event;

import me.horse.port.game.rewound.RewoundDisablerType;

public final class RewoundDisablerEvent extends Event {
    public final RewoundDisablerType type;

    public RewoundDisablerEvent(RewoundDisablerType type) {
        this.type = type;
    }
}
