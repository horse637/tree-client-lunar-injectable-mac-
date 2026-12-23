package me.horse;

import me.horse.config.ConfigManager;
import me.horse.event.EventBus;
import me.horse.module.ModuleManager;
import me.horse.module.impl.render.ClickGuiModule;
import me.horse.util.LagManager;
import me.horse.util.Projection;
import me.horse.util.Rotations;
import net.minecraft.client.Minecraft;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;

public final class Tree {
    public static final String MOD_ID = "tree";
    public static final String NAME = "Tree";
    public static final String VERSION = "0.13.0";
    public static final Logger LOGGER = LogManager.getLogger(NAME);

    private static Tree instance;

    private EventBus eventBus;
    private ModuleManager moduleManager;
    private ConfigManager configManager;
    private boolean menuQueued;

    public static void start() {
        if (instance != null) return;
        instance = new Tree();
        instance.load();
    }

    private void load() {
        eventBus = new EventBus();
        moduleManager = new ModuleManager(eventBus);
        eventBus.subscribe(Rotations.INSTANCE);
        eventBus.subscribe(LagManager.INSTANCE);
        eventBus.subscribe(Projection.INSTANCE);
        configManager = new ConfigManager(new File(Minecraft.getMinecraft().mcDataDir, MOD_ID), moduleManager);

        startEngine();
        moduleManager.init();
        configManager.installPreset("blatant", "/tree/presets/blatant.json");
        configManager.load(ConfigManager.DEFAULT_PROFILE);

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            configManager.saveCurrent();
            me.horse.hook.Dump.run();
        }, "Tree-ConfigSave"));
        LOGGER.info("{} {} loaded with {} modules", NAME, VERSION, moduleManager.getModules().size());
    }

    private void startEngine() {
        try {
            new me.horse.port.Engine();
            me.horse.port.util.ScreenUtil.clientScreen = me.horse.ui.TreeScreen::isMenuOpen;
        } catch (Throwable t) {
            // engine hooks stay off if it can't start, the rest of the client still works
            me.horse.port.Engine.INSTANCE = null;
            LOGGER.error("engine failed to start", t);
        }
    }

    public static Tree get() {
        return instance;
    }

    public static boolean ready() {
        return instance != null;
    }

    // chat closes itself right after a command is sent, so the menu opens at the end of the tick
    public void queueMenu() {
        menuQueued = true;
    }

    public void endTick() {
        moduleManager.syncEngine();
        if (!menuQueued) return;
        menuQueued = false;
        moduleManager.get(ClickGuiModule.class).openMenu();
    }

    public EventBus getEventBus() {
        return eventBus;
    }

    public ModuleManager getModuleManager() {
        return moduleManager;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }
}
