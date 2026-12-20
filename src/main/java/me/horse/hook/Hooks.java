package me.horse.hook;

import me.horse.Tree;
import me.horse.event.impl.FrameEvent;
import me.horse.event.impl.KeyEvent;
import me.horse.event.impl.Render2DEvent;
import me.horse.event.impl.Render3DEvent;
import me.horse.event.impl.TickEvent;
import me.horse.event.impl.WorldLoadEvent;
import me.horse.core.Core;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import org.lwjgl.input.Keyboard;

// stand-ins for the forge events, called from the mixins
public final class Hooks {
    private static final Minecraft mc = Minecraft.getMinecraft();

    private Hooks() {
    }

    public static void tick() {
        Tree.start();
        Tree.get().getEventBus().post(new TickEvent());
        pollKeys();
    }

    public static void endTick() {
        if (Tree.ready()) Tree.get().endTick();
    }

    public static void frame() {
        pollKeys();
        if (mc.thePlayer == null || mc.theWorld == null) return;
        if (Core.eventManager != null) {
            Core.eventManager.call(new me.horse.core.event.events.FrameEvent());
        }
        if (Tree.ready()) {
            Tree.get().getEventBus().post(new FrameEvent());
        }
    }

    public static void worldLoad() {
        if (Tree.ready()) Tree.get().getEventBus().post(new WorldLoadEvent());
    }

    // lunar rewrote the input loop, so keys are polled instead of hooked
    private static final boolean[] down = new boolean[Keyboard.KEYBOARD_SIZE];

    public static void pollKeys() {
        if (!Tree.ready()) return;
        boolean ingame = mc.currentScreen == null;
        for (int key = 1; key < down.length; key++) {
            boolean now = Keyboard.isKeyDown(key);
            if (now && !down[key] && ingame && !Tree.get().getEventBus().post(new KeyEvent(key)).isCancelled()) {
                Tree.get().getModuleManager().onKey(key);
            }
            down[key] = now;
        }
    }

    public static void render2D(float partialTicks) {
        if (mc.thePlayer == null || mc.theWorld == null) return;
        if (Core.eventManager != null) {
            Core.eventManager.call(new me.horse.core.event.events.Render2DEvent(partialTicks));
        }
        if (Tree.ready()) {
            Tree.get().getEventBus().post(new Render2DEvent(new ScaledResolution(mc), partialTicks));
        }
    }

    public static void render3D(float partialTicks) {
        if (Core.eventManager != null) {
            Core.eventManager.call(new me.horse.core.event.events.Render3DEvent(partialTicks));
        }
        if (Tree.ready()) {
            Tree.get().getEventBus().post(new Render3DEvent(partialTicks));
        }
    }

    public static boolean chat(String message) {
        if (!Tree.ready() || !message.trim().equalsIgnoreCase("/tree")) return false;
        Tree.get().queueMenu();
        return true;
    }
}
