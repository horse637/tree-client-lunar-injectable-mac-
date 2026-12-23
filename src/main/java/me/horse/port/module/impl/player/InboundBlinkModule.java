package me.horse.port.module.impl.player;

import me.horse.port.Engine;
import me.horse.port.event.DirectionalPacketEvent;
import me.horse.port.event.EventHandler;
import me.horse.port.event.PreClientTickEvent;
import me.horse.port.game.packet.PacketHold;
import me.horse.port.module.Category;
import me.horse.port.module.Module;
import me.horse.port.setting.BooleanSetting;
import me.horse.port.setting.DelaySetting;
import me.horse.port.setting.ExpandSetting;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.server.S01PacketJoinGame;
import net.minecraft.network.play.server.S40PacketDisconnect;

// velo buffer: everything the server sends waits until this is off, what we send still goes out
public final class InboundBlinkModule extends Module {
    public static InboundBlinkModule INSTANCE;
    public final BooleanSetting autoDisable;
    public final DelaySetting autoDisableDelay;
    private PacketHold hold;

    public InboundBlinkModule() {
        super("Inbound Blink", Category.PLAYER);
        INSTANCE = this;
        ExpandSetting group = new ExpandSetting(this, "Auto-Disable");
        autoDisable = new BooleanSetting(group, "Enabled", false, "Yes", "No");
        group.enabledPredicate = autoDisable::isEnabled;
        autoDisableDelay = new DelaySetting(group);
        autoDisable.addListener((Runnable) () -> autoDisableDelay.resetAction.run());
        notifyToggle = false;
    }

    @EventHandler
    public void onTick(PreClientTickEvent event) {
        if (isEnabled() && autoDisable.isEnabled() && autoDisableDelay.hasElapsed()) setEnabled(false, true);
    }

    @EventHandler
    public void onPacket(DirectionalPacketEvent event) {
        if (event.isCancelled() || !isEnabled()) return;
        if (event.packet instanceof S40PacketDisconnect || event.packet instanceof S01PacketJoinGame) setEnabled(false, true);
        else if (event.outgoing && event.packet instanceof C03PacketPlayer) autoDisableDelay.elapsedTicks++;
    }

    @Override
    public boolean canToggle(boolean enabling) {
        return !enabling || mc.theWorld != null && mc.thePlayer != null && mc.thePlayer.sendQueue != null;
    }

    @Override
    public void onEnable() {
        autoDisableDelay.resetAction.run();
        hold = Engine.inboundPacketQueue.addHold(null, false);
    }

    @Override
    public void onDisable() {
        if (hold != null) Engine.inboundPacketQueue.removeHold(hold);
        hold = null;
    }

    @Override
    public String getDescription() {
        return "Freezes everything the server sends (knockback, broken blocks) until you turn it off. You can still move, hit and place.";
    }
}
