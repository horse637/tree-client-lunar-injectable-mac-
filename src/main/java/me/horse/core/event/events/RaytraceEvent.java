package me.horse.core.event.events;

import me.horse.core.event.Event;

public class RaytraceEvent extends Event {
    private double range;

    public RaytraceEvent(double range) {
        this.range = range;
    }

    public double getRange() {
        return this.range;
    }

    public void setRange(double range) {
        this.range = range;
    }
}
