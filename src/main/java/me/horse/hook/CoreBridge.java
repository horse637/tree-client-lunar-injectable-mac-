package me.horse.hook;

import me.horse.Tree;
import me.horse.core.event.EventTarget;
import me.horse.core.event.events.LivingUpdateEvent;
import me.horse.core.event.events.UpdateEvent;
import me.horse.event.Stage;
import me.horse.util.MC;
import me.horse.util.Rotations;

// feeds our UpdateEvent off the core player hooks so both module sets share one tick and one rotation
public final class CoreBridge implements MC {
    @EventTarget(priority = -10000)
    private void onUpdate(UpdateEvent e) {
        Tree.get().getEventBus().post(new me.horse.event.impl.UpdateEvent(Stage.PRE, mc.thePlayer));
        Rotations.apply(e);
    }

    @EventTarget
    private void onLivingUpdate(LivingUpdateEvent e) {
        Tree.get().getEventBus().post(new me.horse.event.impl.UpdateEvent(Stage.POST, mc.thePlayer));
    }
}
