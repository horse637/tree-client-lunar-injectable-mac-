package me.horse.port.module.impl.player;

import me.horse.port.event.EventHandler;
import me.horse.port.event.PreClientTickEvent;
import me.horse.port.module.Category;
import me.horse.port.module.Module;
import net.minecraft.client.gui.GuiGameOver;

public final class AutoRespawnModule extends Module {
    public static AutoRespawnModule INSTANCE;

    public AutoRespawnModule() {
        super("Auto Respawn", Category.PLAYER);
        INSTANCE = this;
    }

    @EventHandler
    public void onTick(PreClientTickEvent event) {
        if (!isEnabled()) return;
        if (mc.thePlayer != null && mc.currentScreen instanceof GuiGameOver) {
            mc.thePlayer.respawnPlayer();
            mc.displayGuiScreen(null);
        }
    }
}
