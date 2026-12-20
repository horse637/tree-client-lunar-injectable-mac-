package me.horse.port.protocol.interaction;
import net.minecraft.client.entity.EntityPlayerSP;
import me.horse.port.protocol.type.SwingReason;
import me.horse.port.Engine;
public interface InteractionHandler {
    default void swingAndRun(EntityPlayerSP player, SwingReason reason, Runnable action) {
        if (me.horse.port.Engine.mouseClickHelper != null
                && me.horse.port.Engine.mouseClickHelper.left != null
                && me.horse.port.Engine.mouseClickHelper.left.key != null
                && !me.horse.port.Engine.mouseClickHelper.left.swing
                && me.horse.port.Engine.mouseClickHelper.left.key.pressTime < 1) {
            player.sendQueue.getNetworkManager().sendPacket(new net.minecraft.network.play.client.C0APacketAnimation());
        } else {
            player.swingItem();
        }
        action.run();
    }
}
