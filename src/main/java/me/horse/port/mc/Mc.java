package me.horse.port.mc;

import me.horse.port.Engine;
import me.horse.port.game.player.InventoryStateTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.Timer;
import net.minecraft.util.Vec3;

public final class Mc {
    public static boolean noEvent;
    public static final me.horse.port.protocol.ProtocolAdapter protocol = new me.horse.port.protocol.NativeProtocolAdapter();
    public static me.horse.port.util.sunshine.SunshineAnticheat sunshine;

    private Mc() {
    }

    public static boolean isUser(Entity entity) {
        return entity instanceof EntityPlayerSP;
    }

    public static int heldSlot(InventoryPlayer inv) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.thePlayer == null || mc.thePlayer != inv.player || mc.thePlayer.inventory != inv) return inv.currentItem;
        if (InventoryStateTracker.isInServersideGui())
            return mc.playerController != null ? mc.playerController.currentPlayerItem : inv.currentItem;
        return Engine.slotSpoofer != null && Engine.slotSpoofer.active ? Engine.slotSpoofer.slot : inv.currentItem;
    }

    public static void setTimerSpeed(Timer timer, float speed) {
        var tracker = me.horse.port.util.anticheat.ServerTracker.INSTANCE;
        if (speed > 1.0F && tracker != null && tracker.serverState != null && tracker.serverState.antiCheatModel != null
                && tracker.serverState.antiCheatModel.serverType == me.horse.port.server.ServerType.REWOUND
                && Engine.rewoundDisablerTracker != null && !Engine.rewoundDisablerTracker.canUseTimer()) return;
        if (speed != 1.0F && timer.timerSpeed == 1.0F) {
            timer.tree$unscaledElapsedPartialTicks = timer.elapsedPartialTicks;
            timer.tree$unscaledElapsedTicks = timer.elapsedTicks;
        }
        timer.timerSpeed = speed;
    }

    public static void sendPacketNoEvent(NetworkManager net, Packet<?> packet) {
        if (packet == null) return;
        noEvent = true;
        try {
            net.sendPacket(packet);
        } finally {
            noEvent = false;
        }
    }

    public static Vec3 center(AxisAlignedBB bb) {
        return new Vec3(bb.minX + (bb.maxX - bb.minX) * 0.5D, bb.minY + (bb.maxY - bb.minY) * 0.5D, bb.minZ + (bb.maxZ - bb.minZ) * 0.5D);
    }

    public static AxisAlignedBB box(BlockPos pos) {
        return new AxisAlignedBB(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1);
    }

    public static boolean collisionEvents = true;
    public static boolean collisionContext;

    public static java.util.List<AxisAlignedBB> collidingBoxes(net.minecraft.world.World world, Entity entity, AxisAlignedBB bb) {
        return collidingBoxes(world, entity, bb, true, false);
    }

    public static java.util.List<AxisAlignedBB> collidingBoxes(net.minecraft.world.World world, Entity entity, AxisAlignedBB bb, boolean dispatch, boolean context) {
        boolean oldDispatch = collisionEvents, oldContext = collisionContext;
        collisionEvents = dispatch;
        collisionContext = context;
        try {
            return world.getCollidingBoundingBoxes(entity, bb);
        } finally {
            collisionEvents = oldDispatch;
            collisionContext = oldContext;
        }
    }

    public static void sendChatMessage(String msg, boolean addToChat) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) return;
        me.horse.port.event.ChatSendEvent event = new me.horse.port.event.ChatSendEvent(msg, addToChat);
        me.horse.port.event.EventBus.post(event);
        if (event.cancelled) return;
        if (event.addToHistory) mc.ingameGUI.getChatGUI().addToSentMessages(event.message);
        mc.thePlayer.sendChatMessage(event.message);
    }

    public static void drawString(String text, float x, float y, int color, float scale) {
        net.minecraft.client.renderer.GlStateManager.pushMatrix();
        net.minecraft.client.renderer.GlStateManager.translate(x, y, 0);
        net.minecraft.client.renderer.GlStateManager.scale(scale, scale, 1);
        Minecraft.getMinecraft().fontRendererObj.drawString(text, 0, 0, color, false);
        net.minecraft.client.renderer.GlStateManager.popMatrix();
    }

    private static java.lang.reflect.Field mouseButton, mouseState;

    static {
        try {
            mouseButton = field(org.lwjgl.input.Mouse.class, "eventButton");
            mouseState = field(org.lwjgl.input.Mouse.class, "eventState", "event_state");
        } catch (Throwable ignored) {
        }
    }

    private static java.lang.reflect.Field field(Class<?> owner, String... names) {
        for (String name : names) {
            try {
                java.lang.reflect.Field f = owner.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    public static int mouseButton() {
        try {
            return mouseButton != null ? mouseButton.getInt(null) : org.lwjgl.input.Mouse.getEventButton();
        } catch (Throwable t) {
            return org.lwjgl.input.Mouse.getEventButton();
        }
    }

    public static boolean mouseState() {
        try {
            return mouseState != null ? mouseState.getBoolean(null) : org.lwjgl.input.Mouse.getEventButtonState();
        } catch (Throwable t) {
            return org.lwjgl.input.Mouse.getEventButtonState();
        }
    }

    public static void setMouseEvent(int button, boolean state) {
        try {
            if (mouseButton != null) mouseButton.setInt(null, button);
            if (mouseState != null) mouseState.setBoolean(null, state);
        } catch (Throwable ignored) {
        }
    }

    public static <T> T first(java.util.List<T> list) {
        return list.get(0);
    }

    public static <T> T last(java.util.List<T> list) {
        return list.get(list.size() - 1);
    }

    public static <T> T removeFirst(java.util.List<T> list) {
        return list.remove(0);
    }

    public static <T> T removeLast(java.util.List<T> list) {
        return list.remove(list.size() - 1);
    }

    public static double clamp(double v, double min, double max) {
        return Math.min(max, Math.max(min, v));
    }

    public static float clamp(float v, float min, float max) {
        return Math.min(max, Math.max(min, v));
    }
}
