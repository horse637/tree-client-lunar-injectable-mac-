package me.horse.util;

import java.util.concurrent.ThreadLocalRandom;

// slowly wandering random value, picks a new goal every so often and eases to it
public final class Drift {
    private double value = Double.NaN;
    private double goal;
    private long lastGoal;
    private long last;

    public double sample(double min, double max, double periodSec) {
        long now = System.currentTimeMillis();
        ThreadLocalRandom r = ThreadLocalRandom.current();
        if (Double.isNaN(value)) {
            value = r.nextDouble(min, max + 1e-9);
            goal = value;
            last = lastGoal = now;
        }
        if (now - lastGoal > periodSec * 1000 * r.nextDouble(0.6, 1.4)) {
            goal = r.nextDouble(min, max + 1e-9);
            lastGoal = now;
        }
        double dt = Math.min(1, (now - last) / 1000.0);
        last = now;
        value += (goal - value) * Math.min(1, dt / Math.max(0.05, periodSec) * 3);
        return Math.max(min, Math.min(max, value));
    }

    public boolean chance(double min, double max, double periodSec) {
        return ThreadLocalRandom.current().nextDouble() < sample(min, max, periodSec);
    }
}
