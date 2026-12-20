package me.horse.module.impl.render;

import me.horse.event.Listener;
import me.horse.event.Subscribe;
import me.horse.event.impl.UpdateEvent;
import me.horse.module.Category;
import me.horse.module.Module;
import me.horse.module.ModuleInfo;
import me.horse.setting.ModeSetting;
import me.horse.util.Rotations;

// your real rotation stays locked server side (and you keep walking that way) while the camera is free
@ModuleInfo(name = "FreeLook", description = "Look around without turning your player", category = Category.RENDER)
public final class FreeLook extends Module {
    private final ModeSetting perspective = register(new ModeSetting("Switch to", "Third person", "First person", "Third person", "Third person (reverse)"));

    private float yaw, pitch;
    private int oldView;

    @Override
    protected void onEnable() {
        if (mc.thePlayer == null) return;
        yaw = mc.thePlayer.rotationYaw;
        pitch = mc.thePlayer.rotationPitch;
        oldView = mc.gameSettings.thirdPersonView;
        mc.gameSettings.thirdPersonView = perspective.is("First person") ? 0 : perspective.is("Third person") ? 1 : 2;
    }

    @Override
    protected void onDisable() {
        if (mc.thePlayer == null) return;
        mc.thePlayer.rotationYaw = mc.thePlayer.prevRotationYaw = yaw;
        mc.thePlayer.rotationPitch = mc.thePlayer.prevRotationPitch = pitch;
        mc.gameSettings.thirdPersonView = oldView;
    }

    @Subscribe(priority = Subscribe.HIGHEST)
    private final Listener<UpdateEvent> onUpdate = e -> {
        if (e.isPre()) Rotations.set(new float[]{yaw, pitch}, true, 180, true);
    };
}
