package me.horse.module.impl.movement;

import me.horse.event.Listener;
import me.horse.event.Subscribe;
import me.horse.event.impl.MoveInputEvent;
import me.horse.event.impl.PacketEvent;
import me.horse.event.impl.Render2DEvent;
import me.horse.event.impl.TickEvent;
import me.horse.event.impl.UpdateEvent;
import me.horse.module.Category;
import me.horse.module.Module;
import me.horse.module.ModuleInfo;
import me.horse.setting.BooleanSetting;
import me.horse.setting.NumberSetting;
import me.horse.util.InvUtil;
import me.horse.util.PacketUtil;
import me.horse.util.PlaceUtil;
import me.horse.util.RotationUtil;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;
import net.minecraft.util.BlockPos;
import net.minecraft.util.Vec3;
import org.lwjgl.input.Mouse;

// freezes you where you are (even mid air) but everything else still works: hitting, placing, eating
@ModuleInfo(name = "Stasis", description = "Freezes your position while you keep interacting", category = Category.MOVEMENT)
public final class Stasis extends Module {
    private final BooleanSetting hypixel = register(new BooleanSetting("Hypixel mode", true));
    private final NumberSetting resyncEvery = register(new NumberSetting("Resync every", 1, 1, 4, 0.1).unit("s")).visibleWhen(hypixel::isEnabled);
    private final NumberSetting resyncTicks = register(new NumberSetting("Resync ticks", 4, 1, 20, 1)).visibleWhen(hypixel::isEnabled);
    private final BooleanSetting shiftPlace = register(new BooleanSetting("Shift place through walls", false));

    private long frozenAt;
    private int releasing, placeCooldown;
    private volatile boolean syncPending;

    public Stasis() {
        group("Main", hypixel, resyncEvery, resyncTicks, shiftPlace);
    }

    @Override
    protected void onEnable() {
        frozenAt = System.currentTimeMillis();
        releasing = 0;
        syncPending = false;
    }

    private boolean frozen() {
        return releasing == 0;
    }

    @Subscribe(priority = Subscribe.LOWEST)
    private final Listener<MoveInputEvent> onInput = e -> {
        e.forward = 0;
        e.strafe = 0;
        e.jump = false;
    };

    @Subscribe(priority = Subscribe.LOWEST)
    private final Listener<UpdateEvent> onUpdate = e -> {
        if (!e.isPre()) return;
        if (hypixel.isEnabled()) {
            if (releasing > 0) {
                if (--releasing == 0) frozenAt = System.currentTimeMillis();
            } else if (System.currentTimeMillis() - frozenAt >= resyncEvery.getDouble() * 1000) {
                releasing = resyncTicks.getInt();
            }
        } else releasing = 0;
        mc.thePlayer.motionX = mc.thePlayer.motionY = mc.thePlayer.motionZ = 0;
        mc.thePlayer.fallDistance = 0;
    };

    @Subscribe(priority = Subscribe.HIGHEST)
    private final Listener<PacketEvent.Receive> onReceive = e -> {
        if (e.getPacket() instanceof S08PacketPlayerPosLook) syncPending = true;
    };

    @Subscribe(priority = Subscribe.HIGHEST)
    private final Listener<PacketEvent.Send> onSend = e -> {
        if (!(e.getPacket() instanceof C03PacketPlayer)) return;
        // the teleport confirm has to go through or we desync for real
        if (syncPending) {
            syncPending = false;
            return;
        }
        if (!frozen()) return;
        C03PacketPlayer c = (C03PacketPlayer) e.getPacket();
        e.cancel();
        // outside hypixel mode rotations still go out so hits and places aim right
        if (!hypixel.isEnabled() && c.getRotating())
            PacketUtil.sendSilent(new C03PacketPlayer.C05PacketPlayerLook(c.getYaw(), c.getPitch(), c.isOnGround()));
    };

    // sneak + right click places on the first spot along your aim, even behind a block
    @Subscribe
    private final Listener<TickEvent> onTick = e -> {
        if (placeCooldown > 0) placeCooldown--;
        if (!isInGame() || !shiftPlace.isEnabled() || !mc.inGameHasFocus || placeCooldown > 0) return;
        if (!mc.thePlayer.isSneaking() || !Mouse.isButtonDown(1) || !InvUtil.holdingBlock()) return;
        Vec3 eyes = RotationUtil.eyes();
        Vec3 look = RotationUtil.look(mc.thePlayer.rotationYaw, mc.thePlayer.rotationPitch);
        BlockPos last = null;
        for (double d = 0.5; d <= 4.5; d += 0.1) {
            BlockPos p = new BlockPos(eyes.addVector(look.xCoord * d, look.yCoord * d, look.zCoord * d));
            if (p.equals(last)) continue;
            last = p;
            PlaceUtil.Spot spot = PlaceUtil.at(p, false);
            if (spot == null) continue;
            if (PlaceUtil.place(spot, PlaceUtil.faceCenter(spot), false)) placeCooldown = 4;
            return;
        }
    };

    @Subscribe
    private final Listener<Render2DEvent> onRender = e -> {
        if (!isInGame() || !hypixel.isEnabled() || mc.gameSettings.thirdPersonView != 0) return;
        double left = releasing > 0 ? 0 : Math.max(0, resyncEvery.getDouble() - (System.currentTimeMillis() - frozenAt) / 1000.0);
        String text = String.format("%.1fs", left);
        mc.fontRendererObj.drawStringWithShadow(text, e.getResolution().getScaledWidth() / 2f - mc.fontRendererObj.getStringWidth(text) / 2f,
                e.getResolution().getScaledHeight() / 2f + 14, 0xFFFFFFFF);
    };
}
