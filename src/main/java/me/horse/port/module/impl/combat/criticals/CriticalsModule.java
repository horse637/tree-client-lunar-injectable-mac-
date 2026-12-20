package me.horse.port.module.impl.combat.criticals;

import me.horse.port.event.EventHandler;
import me.horse.port.event.MotionEvent;
import me.horse.port.module.Module;
import me.horse.port.module.Category;
import me.horse.port.module.impl.combat.criticals.mode.PacketCriticalsMode;
import me.horse.port.module.impl.combat.criticals.mode.RewoundCriticalsMode;
import me.horse.port.setting.*;

public final class CriticalsModule extends Module {
    public static CriticalsModule INSTANCE;
    public final ModeSetting<CriticalsMode> mode;
    public final NumberSetting delay;
    public int delayTicks;
    public CriticalsModule() {
        super("Criticals", Category.COMBAT);
        INSTANCE = this;
        PacketCriticalsMode packet = new PacketCriticalsMode(this);
        RewoundCriticalsMode rewound = new RewoundCriticalsMode(this);
        mode = new ModeSetting<>(this, "Mode", packet, packet, rewound);
        delay = new NumberSetting(this, "Delay", 15, 1, 20, 1,
                () -> mode.getValue() instanceof RewoundCriticalsMode).formatter(NumberSetting.TICKS);
    }
    @Override public void onEnable() { delayTicks = 0; }
    @Override public String getSuffix() {
        return mode.getValue() instanceof RewoundCriticalsMode
                ? mode.getValue().getName()
                : mode.getValue().getName() + " " + delay.getInt();
    }
    public void resetDelay() { delayTicks = delay.getInt(); }

    @EventHandler public void onMotion(MotionEvent event) {
        if (!isEnabled()) return;
        if (!event.pre && delayTicks >= 1) --delayTicks;
    }
}
