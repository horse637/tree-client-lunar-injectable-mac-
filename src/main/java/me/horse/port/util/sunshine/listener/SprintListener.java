package me.horse.port.util.sunshine.listener;
import me.horse.port.util.sunshine.tracker.PositionKey;
public interface SprintListener extends CheckListener {
    void onRotation(PositionKey from, PositionKey to);
}
