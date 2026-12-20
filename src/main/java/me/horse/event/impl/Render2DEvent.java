package me.horse.event.impl;

import me.horse.event.Event;
import net.minecraft.client.gui.ScaledResolution;

public final class Render2DEvent extends Event {
    private final ScaledResolution resolution;
    private final float partialTicks;

    public Render2DEvent(ScaledResolution resolution, float partialTicks) {
        this.resolution = resolution;
        this.partialTicks = partialTicks;
    }

    public ScaledResolution getResolution() {
        return resolution;
    }

    public float getPartialTicks() {
        return partialTicks;
    }
}
