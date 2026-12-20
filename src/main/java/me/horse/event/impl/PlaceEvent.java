package me.horse.event.impl;

import me.horse.event.Event;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.Vec3;

// right click on a block, cancel to stop the place
public final class PlaceEvent extends Event {
    private final BlockPos pos;
    private final EnumFacing side;
    private final Vec3 hit;

    public PlaceEvent(BlockPos pos, EnumFacing side, Vec3 hit) {
        this.pos = pos;
        this.side = side;
        this.hit = hit;
    }

    public BlockPos getPos() {
        return pos;
    }

    public EnumFacing getSide() {
        return side;
    }

    public Vec3 getHit() {
        return hit;
    }
}
