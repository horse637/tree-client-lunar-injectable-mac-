package me.horse.port.event;

public final class BindChangeEvent extends Event {
    public me.horse.port.bind.Bind bind;
    public java.util.List<me.horse.port.bind.BindKey> removed;
    public java.util.List<me.horse.port.bind.BindKey> added;

    public BindChangeEvent(me.horse.port.bind.Bind bind, java.util.List<me.horse.port.bind.BindKey> removed, java.util.List<me.horse.port.bind.BindKey> added) {
        this.bind = bind; this.removed = removed; this.added = added;
    }
}
