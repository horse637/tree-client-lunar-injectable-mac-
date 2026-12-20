package me.horse.port.util.sunshine.check.packet;
public abstract class ExpectedReply {
    public abstract boolean matches(ExpectedReply other);
}
