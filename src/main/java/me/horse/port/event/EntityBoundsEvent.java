package me.horse.port.event;

import me.horse.port.Engine;
import me.horse.port.game.entity.tracker.ServerPositionEntry;
import me.horse.port.game.entity.tracker.ServerPositionTracker;
import java.util.Objects;
import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import me.horse.port.module.impl.combat.backtrack.BackTrackModule;

public final class EntityBoundsEvent extends Event {
    public Object field4;
    public Object field8;

    public static AxisAlignedBB getRenderBoundingBox(Entity entity) {
        AxisAlignedBB box = entity.getEntityBoundingBox();
        ServerPositionTracker tracker = ServerPositionTracker.INSTANCE;
        if (tracker == null) return box;
        Objects.requireNonNull(Engine.entityTrackerService);
        Objects.requireNonNull(BackTrackModule.INSTANCE);
        boolean suppressed = BackTrackModule.INSTANCE.target != null;
        if (!suppressed && !tracker.trackingActive) {
            tracker.resyncPositions();
        }
        tracker.trackingActive = !suppressed;
        if (suppressed || entity.ridingEntity != null) return box;
        ServerPositionEntry entry = (ServerPositionEntry) tracker.entries.get(entity.getEntityId());
        if (entry == null) return box;
        if (entry.entity == entity) return entry.boundingBox;
        synchronized (tracker.entries) {
            if (tracker.entries.get(entity.getEntityId()) == entry) {
                tracker.entries.remove(entity.getEntityId());
            }
        }
        return box;
    }
}
