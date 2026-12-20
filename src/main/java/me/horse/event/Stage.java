package me.horse.event;

public enum Stage {
    PRE,
    POST;

    public boolean isPre() {
        return this == PRE;
    }
}
