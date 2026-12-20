package me.horse.port.event;

public final class ControllerUpdatePhaseEvent extends Event {
    public boolean pre;

    public ControllerUpdatePhaseEvent(boolean pre) {
        this.pre = pre;
    }
}
