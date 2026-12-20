package me.horse.core.module.modules;

import me.horse.core.Core;
import me.horse.core.enums.BlinkModules;
import me.horse.core.event.EventTarget;
import me.horse.core.event.events.LoadWorldEvent;
import me.horse.core.event.events.PostTickEvent;
import me.horse.core.module.Module;
import me.horse.core.property.properties.IntProperty;
import me.horse.core.property.properties.ModeProperty;

public class Blink extends Module {
    public final ModeProperty mode = new ModeProperty("mode", 0, new String[]{"DEFAULT", "PULSE"});
    public final IntProperty ticks = new IntProperty("ticks", 200, 0, 12000);

    public Blink() {
        super("Blink", false, 0);
    }

    @EventTarget(priority = -100)
    public void onPostTick(PostTickEvent event) {
        if (!this.isEnabled()) {
            return;
        }
        if (Core.blinkManager.getBlinkingModule() != BlinkModules.BLINK) {
            this.setEnabled(false);
            return;
        }
        if (this.ticks.getValue() > 0 && Core.blinkManager.countMovementPackets() > (long) this.ticks.getValue()) {
            switch (this.mode.getValue()) {
                case 0:
                    this.setEnabled(false);
                    break;
                case 1:
                    Core.blinkManager.setBlinkState(false, BlinkModules.BLINK);
                    Core.blinkManager.setBlinkState(true, BlinkModules.BLINK);
                    break;
            }
        }
    }

    @EventTarget
    public void onLoadWorld(LoadWorldEvent event) {
        this.setEnabled(false);
    }

    @Override
    public void onEnabled() {
        Core.blinkManager.setBlinkState(false, Core.blinkManager.getBlinkingModule());
        Core.blinkManager.setBlinkState(true, BlinkModules.BLINK);
    }

    @Override
    public void onDisabled() {
        Core.blinkManager.setBlinkState(false, BlinkModules.BLINK);
    }
}
