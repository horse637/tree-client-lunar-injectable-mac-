package me.horse.util;

public final class MsTimer {
    private long last = System.currentTimeMillis();

    public boolean passed(double ms) {
        return System.currentTimeMillis() - last >= ms;
    }

    public long elapsed() {
        return System.currentTimeMillis() - last;
    }

    public void reset() {
        last = System.currentTimeMillis();
    }
}
