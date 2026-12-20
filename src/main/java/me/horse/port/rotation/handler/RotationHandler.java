package me.horse.port.rotation.handler;

import me.horse.port.event.EventHandler;
import me.horse.port.event.Listener;
import me.horse.port.event.MouseDeltaEvent;
import me.horse.port.rotation.RotationModel;
import me.horse.port.util.MinecraftInstance;
import me.horse.port.util.RotationUtil;
import me.horse.port.util.Vec2f;
import me.horse.port.util.anticheat.ServerTracker;
import me.horse.port.game.player.InventoryStateTracker;

public final class RotationHandler implements Listener, MinecraftInstance {
    public static final RotationHandler INSTANCE = new RotationHandler();
    public RotationModel model;
    public Vec2f target;
    public Vec2f previous;
    public boolean active;
    public boolean requested;
    public boolean updating;
    public boolean field19;
    private Object field20;

    public static void reset() {
        RotationHandler state = INSTANCE;
        if (!state.active || state.requested) return;
        state.updating = true;
        if (!InventoryStateTracker.isInServersideGui() && mc.thePlayer != null)
            me.horse.port.mc.EntityRendererPatch.updateMouseInput(mc.entityRenderer, 1.0F);
        state.updating = false;
        if (ServerTracker.INSTANCE.mouseOverOverridden) return;
        float old = mc.thePlayer.rotationYawHead;
        mc.thePlayer.rotationYawHead = mc.thePlayer.rotationYaw;
        mc.entityRenderer.getMouseOver(1.0F);
        mc.thePlayer.rotationYawHead = old;
    }

    @EventHandler(priority = -20) public void onMouseInput(MouseDeltaEvent event) {
        if (previous == null || target == null || mc.thePlayer == null || !active) {
            field19 = false; updating = false; return;
        }
        if (!requested) {
            target = RenderRotationTracker.INSTANCE.rotation;
            if (target == null) { field19 = false; updating = false; return; }
        }
        if (updating) updating = false;
        float sensitivity = event.sensitivity;
        Vec2f next = model.apply(previous, target, event.partialTicks);
        float dy = (next.y - mc.thePlayer.rotationPitch) / 0.15F / sensitivity;
        if (!mc.gameSettings.invertMouse) dy *= -1.0F;
        event.deltaX = (next.x - mc.thePlayer.rotationYaw) / 0.15F / sensitivity;
        event.deltaY = dy;
        event.silent = true;
        if (!requested && RotationUtil.angularDistance(next, target) < 0.001D) {
            RenderRotationTracker.INSTANCE.unwrapPlayerYaw(next);
            field19 = false; model = null; target = null; active = false;
        }
    }

    public static void beginTick() {
        if (mc.thePlayer == null) return;
        release();
        RotationHandler state = INSTANCE;
        if (state.requested) {
            state.target = RenderRotationTracker.INSTANCE.rotation;
            state.requested = false;
        }
        state.previous = new Vec2f(mc.thePlayer.rotationYaw, mc.thePlayer.rotationPitch);
    }

    public static void rotate(RotationModel model, float yaw, float pitch) {
        RotationHandler state = INSTANCE;
        state.target = new Vec2f(yaw, pitch);
        state.model = model;
        state.requested = true;
        state.active = true;
        state.updating = true;
        if (InventoryStateTracker.isInServersideGui()) { state.updating = false; return; }
        if (mc.thePlayer != null) me.horse.port.mc.EntityRendererPatch.updateMouseInput(mc.entityRenderer, 1.0F);
        state.updating = false;
    }

    public static void release() {
        RotationHandler state = INSTANCE;
        if (!state.active) return;
        state.updating = true;
        if (!InventoryStateTracker.isInServersideGui() && mc.thePlayer != null)
            me.horse.port.mc.EntityRendererPatch.updateMouseInput(mc.entityRenderer, 1.0F);
        state.updating = false;
    }
}
