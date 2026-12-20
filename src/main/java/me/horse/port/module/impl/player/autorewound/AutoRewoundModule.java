package me.horse.port.module.impl.player.autorewound;

import me.horse.port.Engine;
import me.horse.port.game.rewound.RewoundGame;
import me.horse.port.module.Category;
import me.horse.port.module.Module;
import me.horse.port.module.impl.player.autorewound.feature.AutoGG;
import me.horse.port.module.impl.player.autorewound.feature.AutoPlay;
import me.horse.port.module.impl.player.autorewound.feature.PitFeature;
import me.horse.port.module.impl.render.hud.HUDModule;
import me.horse.port.server.ServerType;
import me.horse.port.setting.BooleanSetting;
import me.horse.port.setting.ModeSetting;
import me.horse.port.ui.hud.toggled.ToggledList;
import me.horse.port.util.anticheat.ServerTracker;

public final class AutoRewoundModule extends Module {
    public static AutoRewoundModule INSTANCE;
    public final BooleanSetting showModulesAsHypixel;
    public final ModeSetting<HideBotsMode> hideBots;

    public AutoRewoundModule() {
        super("Auto Rewound", Category.PLAYER);
        INSTANCE = this;
        setHidden(false);
        new AutoGG(this);
        new AutoPlay(this);
        new PitFeature(this);
        showModulesAsHypixel = new BooleanSetting(this, "Show modules as Hypixel", false, "On", "Off");
        showModulesAsHypixel.setDescription("Gives rewound modules a Hypixel suffix on Rewound server.");
        showModulesAsHypixel.addListener(() -> {
            if (ToggledList.INSTANCE != null) {
                ToggledList.INSTANCE.refresh();
            }
        });
        hideBots = new ModeSetting<>(this, "Hide bots", HideBotsMode.NEVER, HideBotsMode.values());
        hideBots.setDescription("Hides bots in the player list HUD widget.");
        hideBots.addListener(() -> {
            if (HUDModule.INSTANCE_ALT != null && HUDModule.INSTANCE_ALT.playerList != null) {
                HUDModule.INSTANCE_ALT.playerList.needsRebuild = true;
            }
        });
    }

    public boolean isActive() {
        return isEnabled()
                && ServerTracker.INSTANCE.serverState != null
                && ServerTracker.INSTANCE.serverState.antiCheatModel != null
                && ServerTracker.INSTANCE.serverState.antiCheatModel.serverType == ServerType.REWOUND;
    }

    public boolean shouldHideBots() {
        if (!isActive()) return false;
        return switch (hideBots.getValue()) {
            case NEVER -> false;
            case ALWAYS -> true;
            case PIT_ONLY -> Engine.rewoundGameTracker.state.game == RewoundGame.PIT;
        };
    }
}
