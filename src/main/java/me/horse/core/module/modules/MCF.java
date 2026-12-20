package me.horse.core.module.modules;

import me.horse.core.Core;
import me.horse.core.event.EventTarget;
import me.horse.core.event.events.KeyEvent;
import me.horse.core.module.Module;
import me.horse.core.util.ChatUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MovingObjectPosition;

public class MCF extends Module {
    private static final Minecraft mc = Minecraft.getMinecraft();

    public MCF() {
        super("MCF", false, 0, true);
    }

    @EventTarget
    public void onKey(KeyEvent event) {
        if (!this.isEnabled() || event.getKey() != -98) {
            return;
        }
        if (mc.objectMouseOver != null
                && mc.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.ENTITY
                && mc.objectMouseOver.entityHit instanceof EntityPlayer) {
            String targetName = mc.objectMouseOver.entityHit.getName();
            if (!Core.friendManager.contains(targetName)) {
                Core.friendManager.add(targetName);
                ChatUtil.sendFormatted(String.format("%sAdded &o%s&r to your friend list&r", Core.clientName, targetName));
            } else {
                Core.friendManager.remove(targetName);
                ChatUtil.sendFormatted(String.format("%sRemoved &o%s&r from your friend list&r", Core.clientName, targetName));
            }
        }
    }
}
