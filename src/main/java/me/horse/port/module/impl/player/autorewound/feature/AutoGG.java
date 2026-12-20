package me.horse.port.module.impl.player.autorewound.feature;

import me.horse.port.Engine;
import me.horse.port.event.EventHandler;
import me.horse.port.event.RewoundGameEndedEvent;
import me.horse.port.module.impl.player.autorewound.AutoRewoundModule;
import me.horse.port.setting.BooleanSetting;
import me.horse.port.setting.ExpandSetting;
import me.horse.port.setting.StringSetting;
import java.util.List;

public final class AutoGG extends AutoRewoundFeature {
    public static AutoGG INSTANCE;
    public final BooleanSetting enabled;
    public final StringSetting message;

    public AutoGG(AutoRewoundModule owner) {
        super(owner);
        INSTANCE = this;
        ExpandSetting group = new ExpandSetting(owner, "Auto GG");
        enabled = new BooleanSetting(group, "Enabled", true, "Yes", "No");
        group.enabledPredicate = () -> enabled.isEnabled();
        message = new StringSetting(group, "Message", List.of("gg"), 1, 100, null);
    }

    @Override
    protected boolean isFeatureEnabled() {
        return enabled.isEnabled();
    }

    @EventHandler
    public void onGameEnd(RewoundGameEndedEvent event) {
        if (!isActive()) return;
        String text = me.horse.port.mc.Mc.first(message.getValue());
        if (!text.isEmpty()) {
            Engine.chatMessageSender.sendMessage("/ac " + text, false);
        }
    }
}
