package me.horse.hook;

import me.horse.port.event.EventBus;
import me.horse.port.event.KeyBindingUpdateEvent;
import me.horse.port.mc.PlayerPatch;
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

import java.util.HashSet;
import java.util.Set;

// stand-ins for the forge events, called from the mixins
public final class Hooks {
    private static final Minecraft mc = Minecraft.getMinecraft();

    private Hooks() {
    }

    public static void tick() {
        live("tick");
        Tree.start();
        Tree.get().getEventBus().post(new TickEvent());
        pollKeys();
    }

    public static void endTick() {
        if (Tree.ready()) Tree.get().endTick();
    }

    private static final Set<String> live = new HashSet<>();
    private static long frameId;
    private static long lastFrameAt;

    // logs each hook the first time it fires, so the game log shows what lunar lets through
    public static void live(String hook) {
        if (live.add(hook)) Tree.LOGGER.info("hook live: {}", hook);
    }

    public static void frame() {
        live("frame");
        frameId++;
        lastFrameAt = System.currentTimeMillis();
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
        new Thread(Dump::run, "Tree-Dump").start();
        if (Tree.ready()) Tree.get().getEventBus().post(new WorldLoadEvent());
    }

    // lunar rewrote the input loop, so keys are polled instead of hooked
    private static final boolean[] down = new boolean[Keyboard.KEYBOARD_SIZE];
    private static final boolean[] buttons = new boolean[8];

    public static void pollKeys() {
        if (!Tree.ready()) return;
        boolean ingame = mc.currentScreen == null;
        for (int key = 1; key < down.length; key++) {
            boolean now = Keyboard.isKeyDown(key);
            if (now != down[key] && ingame && PlayerPatch.on()) {
                if (now) EventBus.post(new KeyBindingUpdateEvent(key));
                else me.horse.port.Engine.INSTANCE.bindManager.dispatchKey(new me.horse.port.bind.KeyboardKey(key));
            }
            if (now && !down[key] && ingame && !Tree.get().getEventBus().post(new KeyEvent(key)).isCancelled()) {
                Tree.get().getModuleManager().onKey(key);
            }
            down[key] = now;
        }
        for (int button = 0; button < buttons.length; button++) {
            boolean now = org.lwjgl.input.Mouse.isButtonDown(button);
            if (now != buttons[button] && ingame) {
                if (PlayerPatch.on()) EventBus.post(new me.horse.port.event.MouseButtonInputEvent(button, now));
                // side and middle buttons can be binds too, stored like minecraft does (button - 100)
                if (now && button > 1) Tree.get().getModuleManager().onKey(button - 100);
            }
            buttons[button] = now;
        }
    }

    // lunar draws the vanilla hud through its own cached pass, so anything drawn there can vanish. just log it
    public static void overlay(String via, float partialTicks) {
        live("overlay/" + via);
    }

    // draw our hud last, on top of everything lunar did this frame
    public static void frameEnd(float partialTicks) {
        live("frameEnd");
        if (mc.thePlayer == null || mc.theWorld == null || mc.gameSettings.hideGUI) return;
        if (mc.currentScreen != null && !(mc.currentScreen instanceof net.minecraft.client.gui.GuiChat)) return;
        mc.entityRenderer.setupOverlayRendering();
        net.minecraft.client.renderer.GlStateManager.disableLighting();
        net.minecraft.client.renderer.GlStateManager.disableDepth();
        net.minecraft.client.renderer.GlStateManager.enableTexture2D();
        net.minecraft.client.renderer.GlStateManager.enableBlend();
        net.minecraft.client.renderer.GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        net.minecraft.client.renderer.GlStateManager.enableAlpha();
        net.minecraft.client.renderer.GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        render2D(partialTicks);
        net.minecraft.client.renderer.GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        net.minecraft.client.renderer.GlStateManager.enableDepth();
    }

    private static void render2D(float partialTicks) {
        if (mc.thePlayer == null || mc.theWorld == null) return;
        if (Core.eventManager != null) {
            Core.eventManager.call(new me.horse.core.event.events.Render2DEvent(partialTicks));
        }
        if (Tree.ready()) {
            Tree.get().getEventBus().post(new Render2DEvent(new ScaledResolution(mc), partialTicks));
        }
        if (me.horse.port.Engine.INSTANCE != null) {
            me.horse.port.event.Render2DEvent event = me.horse.port.event.EventBus.post(
                    new me.horse.port.event.Render2DEvent(new ScaledResolution(mc), partialTicks));
            event.runPostTasks();
        }
    }

    public static void render3D(float partialTicks) {
        live("render3D");
        if (Core.eventManager != null) {
            Core.eventManager.call(new me.horse.core.event.events.Render3DEvent(partialTicks));
        }
        if (Tree.ready()) {
            Tree.get().getEventBus().post(new Render3DEvent(partialTicks));
        }
        if (me.horse.port.Engine.INSTANCE != null) {
            me.horse.port.event.EventBus.post(new me.horse.port.event.Render3DEvent(partialTicks));
        }
    }

    public static boolean chat(String message) {
        if (!Tree.ready() || !message.trim().equalsIgnoreCase("/tree")) return false;
        Tree.get().queueMenu();
        return true;
    }
}
