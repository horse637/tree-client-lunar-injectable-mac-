package me.horse.port.module.impl.player.fastuse;

import me.horse.port.module.Category;
import me.horse.port.module.Module;
import me.horse.port.module.impl.player.fastuse.feature.AutomationFeature;
import me.horse.port.module.impl.player.fastuse.feature.BlockBreakingFeature;
import me.horse.port.module.impl.player.fastuse.feature.EatingFeature;
import me.horse.port.setting.ModeOption;

public final class FastUseModule extends Module {
    public static FastUseModule INSTANCE;
    public final BlockBreakingFeature blockBreaking;
    public final AutomationFeature automation;
    public final EatingFeature eating;
    public final FastUseFeature[] features;

    public FastUseModule() {
        super("Fast Use", Category.PLAYER);
        INSTANCE = this;
        blockBreaking = new BlockBreakingFeature(this);
        automation = new AutomationFeature(this);
        eating = new EatingFeature(this);
        features = new FastUseFeature[] {blockBreaking, automation, eating};
    }

    @Override public void onEnable() {
        for (FastUseFeature feature : features) feature.onEnable();
    }

    @Override public void onDisable() {
        for (FastUseFeature feature : features) feature.onDisable();
    }

    public enum EatingMode implements ModeOption {
        VANILLA("Vanilla"), PINGLESS("Pingless");
        private final String displayName;
        EatingMode(String displayName) { this.displayName = displayName; }
        @Override public String getName() { return displayName; }
    }
}
