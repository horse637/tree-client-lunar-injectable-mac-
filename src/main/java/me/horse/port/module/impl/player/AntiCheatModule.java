package me.horse.port.module.impl.player;

import me.horse.port.anticheat.AntiCheat;
import me.horse.port.module.Category;
import me.horse.port.module.Module;
import me.horse.port.setting.BooleanSetting;
import me.horse.port.util.anticheat.ServerTracker;
import java.util.Collection;

public final class AntiCheatModule extends Module {
    public static AntiCheatModule INSTANCE;
    public static boolean restrictionsEnabled;
    public final BooleanSetting notifications;

    public AntiCheatModule() {
        super("Anti Cheat", Category.PLAYER);
        INSTANCE = this;
        notifications = new BooleanSetting(this, "Notifications", true);
        notifications.setDescription("Receive notifications for blocked features");
        flags |= 2;
        savedFlags |= 2;
        flags &= ~4;
        savedFlags &= ~4;
        restrictionsEnabled = true;
    }
    public boolean shouldNotifyBlockedFeatures() {
        return restrictionsEnabled && notifications.isEnabled() && !notifications.isHidden();
    }
    @Override public void onEnable() { restrictionsEnabled = true; }
    @Override public void onDisable() { restrictionsEnabled = false; }
    @Override public String getSuffix() {
        var state = ServerTracker.INSTANCE.serverState;
        if (state == null || state.featureBlocker == null) return null;
        Collection<AntiCheat> detected = state.featureBlocker.antiCheats.values();
        if (detected.isEmpty()) return null;
        StringBuilder result = new StringBuilder();
        int index = 0;
        for (AntiCheat antiCheat : detected) {
            result.append(antiCheat.name);
            if (index++ != detected.size() - 1) result.append(", ");
        }
        return result.toString();
    }
    @Override public String getDescription() {
        return "Automatically detects the anti-cheat running and blocks Engine features that would not bypass";
    }
}
