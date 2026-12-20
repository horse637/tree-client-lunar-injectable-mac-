package me.horse.ui.render;

// frame-rate independent ease-out towards a target
public final class Animation {
    private final float speed;
    private float value;
    private float target;
    private long last = System.nanoTime();

    public Animation(float value, float speed) {
        this.value = value;
        this.target = value;
        this.speed = speed;
    }

    public float get() {
        long now = System.nanoTime();
        float dt = Math.min((now - last) / 1e9f, 0.1f);
        last = now;
        if (value != target) {
            value += (target - value) * (1 - (float) Math.exp(-speed * dt));
            if (Math.abs(target - value) < 0.001f) value = target;
        }
        return value;
    }

    public Animation set(float target) {
        this.target = target;
        return this;
    }

    public Animation set(boolean on) {
        return set(on ? 1 : 0);
    }

    public void snap(float value) {
        this.value = value;
        this.target = value;
        last = System.nanoTime();
    }

    public float target() {
        return target;
    }
}
