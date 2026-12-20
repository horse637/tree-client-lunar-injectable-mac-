package me.horse.port.module.impl.movement.noslowdown;

import me.horse.port.anticheat.feature.Feature;
import me.horse.port.event.EventHandler;
import me.horse.port.event.ItemSlowdownEvent;
import me.horse.port.event.MovementInputEvent;
import me.horse.port.event.SprintEvent;
import me.horse.port.event.SprintState;
import me.horse.port.setting.BooleanSetting;

public final class VanillaNoSlowMode extends NoSlowMode {
    public static VanillaNoSlowMode INSTANCE;
    public final BooleanSetting sneaking;
    public final BooleanSetting slowness;

    public VanillaNoSlowMode(NoSlowdownModule module, Feature feature) {
        super(module, "Vanilla", feature);
        INSTANCE = this;
        sneaking = new BooleanSetting(module, "Sneaking", true,
                () -> module.mode.getValue() != this);
        sneaking.setDisplayName("vanillaSneaking");
        slowness = new BooleanSetting(module, "Slowness", true,
                () -> module.mode.getValue() != this);
        slowness.setDisplayName("vanillaSlowness");
    }

    @EventHandler
    public void onItemSlowdown(ItemSlowdownEvent event) {
        if (isActive()) event.apply = false;
    }

    @EventHandler
    public void onSprint(SprintEvent event) {
        if (isActive() && event.state == SprintState.SLOWNESS && slowness.isEnabled()) event.cancelled = true;
    }

    @EventHandler
    public void onSneakSlowdown(MovementInputEvent event) {
        if (isActive() && sneaking.isEnabled()) event.sneakMultiplier = 1.0;
    }

    @Override
    public boolean removesSlowdown() {
        return true;
    }

    @Override
    public boolean isBlocking() {
        return false;
    }
}
