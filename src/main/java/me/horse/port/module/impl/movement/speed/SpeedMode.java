package me.horse.port.module.impl.movement.speed;

import me.horse.port.setting.ModeOption;
import me.horse.port.util.MinecraftInstance;
import me.horse.port.util.MovementUtil;
import me.horse.port.util.SimulationPlayer;
import net.minecraft.entity.Entity;

public abstract class SpeedMode<S extends SpeedState> implements MinecraftInstance, ModeOption {
    protected final SpeedModule module;
    public final me.horse.port.anticheat.feature.Feature feature;
    protected SpeedMode(SpeedModule module, String name) {
        this.module = module;
        this.feature = new me.horse.port.anticheat.feature.Feature(name, false);
    }
    protected SpeedMode(SpeedModule module, me.horse.port.anticheat.feature.Feature feature) {
        this.module = module;
        this.feature = feature;
    }
    @Override public String getName() { return feature.name; }
    public abstract S createState(Entity entity);
    public abstract void update(S state);

    public void strafe(Entity entity, double speed) {
        float direction = (float) ((entity instanceof SimulationPlayer ? entity.rotationYaw : MovementUtil.getDirection())
                * 0.0174532925199433D);
        entity.motionX = -Math.sin(direction) * speed;
        entity.motionZ = Math.cos(direction) * speed;
    }

    public boolean canRun() { return true; }
}
