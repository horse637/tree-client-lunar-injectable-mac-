package me.horse.port.module.impl.movement.speed;

import net.minecraft.entity.Entity;
import me.horse.port.util.RandomUtil;

public final class HypixelSpeedMode extends SpeedMode<HypixelSpeedState> {
    static { RandomUtil.RANDOM.nextDouble(); }
    public HypixelSpeedMode(SpeedModule module) { super(module, "Hypixel"); }
    @Override public HypixelSpeedState createState(Entity entity) { return new HypixelSpeedState(entity); }
    @Override public void update(HypixelSpeedState state) { }
}
