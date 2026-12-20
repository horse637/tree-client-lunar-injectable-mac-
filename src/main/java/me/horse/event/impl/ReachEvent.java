package me.horse.event.impl;

import me.horse.event.Event;

// crosshair entity pick, reach is the 3 block limit and expand grows every hitbox
public final class ReachEvent extends Event {
    public double reach = 3;
    public double expand;
}
