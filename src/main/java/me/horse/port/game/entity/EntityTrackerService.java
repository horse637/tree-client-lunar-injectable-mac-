package me.horse.port.game.entity;

import me.horse.port.event.Listener;
import me.horse.port.game.entity.tracker.ServerPositionTracker;

public final class EntityTrackerService implements Listener {
    public final ServerPositionTracker tracker;
    public final TrackedPacketFilter filter;
    public Object field12;

    public EntityTrackerService(ServerPositionTracker tracker) {
        this.tracker = tracker;
        this.filter = new TrackedPacketFilter();
    }
}
