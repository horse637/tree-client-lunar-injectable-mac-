package me.horse.port.module.impl.combat.criticals;

import me.horse.port.event.Listener;
import me.horse.port.setting.ModeOption;
import me.horse.port.util.MinecraftInstance;
import me.horse.port.protocol.interaction.NativeInteractionHandler;

public abstract class CriticalsMode implements Listener, MinecraftInstance, ModeOption {
    public final CriticalsModule module;
    private final String name;

    protected CriticalsMode(CriticalsModule module, String name) { this.module = module; this.name = name; }

    protected void sendOffsets(double... offsets) {
        var handler = (NativeInteractionHandler) me.horse.port.mc.Mc.protocol.interactionHandler;
        for (double offset : offsets) {
            var player = mc.thePlayer;
            player.sendQueue.addToSendQueue(handler.createWalkingUpdatePacket(player, false,
                    player.posX, player.posY + offset, player.posZ, player.rotationYaw, player.rotationPitch));
        }
    }
    @Override public String getName() { return name; }
    public boolean isEnabled() { return module.isEnabled() && module.mode.getValue() == this; }
}
