package me.horse.port.bridge;

import me.horse.port.Engine;
import me.horse.port.module.impl.combat.AutoClickerModule;
import me.horse.port.module.impl.combat.killaura.KillAuraModule;
import me.horse.port.module.impl.combat.killaura.target.TargetInfo;
import net.minecraft.entity.EntityLivingBase;

// for our own modules that need to know what the engine is doing
public final class EngineState {
    private EngineState() {
    }

    public static EntityLivingBase auraTarget() {
        if (Engine.INSTANCE == null || !KillAuraModule.INSTANCE.isEnabled() || KillAuraModule.INSTANCE.targetSelector == null) return null;
        TargetInfo info = KillAuraModule.INSTANCE.targetSelector.rotationTarget;
        return info == null ? null : info.entity.entity;
    }

    public static boolean autoClicking() {
        return Engine.INSTANCE != null && AutoClickerModule.INSTANCE.isEnabled();
    }
}
