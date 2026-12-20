package me.horse.port.rotation;

import me.horse.port.util.Vec2f;

public interface RotationModel {
    Vec2f apply(Vec2f from, Vec2f to, float factor);
}
