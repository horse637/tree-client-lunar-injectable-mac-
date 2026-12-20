package me.horse.module.impl.combat;

import me.horse.event.Listener;
import me.horse.event.Subscribe;
import me.horse.event.impl.AttackEvent;
import me.horse.event.impl.FrameEvent;
import me.horse.event.impl.MoveInputEvent;
import me.horse.event.impl.PacketEvent;
import me.horse.event.impl.TickEvent;
import me.horse.mixin.IAccessorMinecraft;
import me.horse.module.Category;
import me.horse.module.Module;
import me.horse.module.ModuleInfo;
import me.horse.setting.BooleanSetting;
import me.horse.setting.ModeSetting;
import me.horse.setting.NumberSetting;
import me.horse.util.InvUtil;
import me.horse.util.LagManager;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Timer;
import org.lwjgl.input.Mouse;

import java.util.concurrent.ThreadLocalRandom;

// more of your hits land while falling, which is what makes them crit
@ModuleInfo(name = "Criticals", description = "Land more critical hits", category = Category.COMBAT)
public final class Criticals extends Module {
    private final ModeSetting mode = register(new ModeSetting("Mode", "Packet", "Packet", "Timer", "Jump"));
    private final NumberSetting maxDelay = register(new NumberSetting("Maximum delay", 100, 50, 300, 10).unit("ms")).visibleWhen(() -> mode.is("Packet"));
    private final NumberSetting timerSpeed = register(new NumberSetting("Timer speed", 0.85, 0.5, 1, 0.01).unit("x")).visibleWhen(() -> mode.is("Timer"));
    private final NumberSetting boost = register(new NumberSetting("Boost", 0, 0, 250, 50).unit("ms")).visibleWhen(() -> mode.is("Timer"));
    private final NumberSetting chance = register(new NumberSetting("Chance", 100, 0, 100, 1).unit("%"));
    private final BooleanSetting mousePressed = register(new BooleanSetting("Mouse pressed", false));
    private final BooleanSetting holdingWeapon = register(new BooleanSetting("Holding weapon", false));
    private final BooleanSetting skipLiquid = register(new BooleanSetting("Skip in liquid", true));

    private int window;
    private boolean lucky;
    private int sinceAttack = 100;
    private volatile boolean packetReady;
    private volatile boolean falling;
    private volatile double lastY;
    private long hold;
    private boolean slowing;
    private boolean timerChanged;
    private double debt;
    private long lastFrame;
    private boolean jumpNow;

    public Criticals() {
        group("Main", mode, maxDelay, timerSpeed, boost, chance);
        group("Conditions", mousePressed, holdingWeapon, skipLiquid);
    }

    @Override
    public String getSuffix() {
        return mode.get();
    }

    @Override
    protected void onDisable() {
        LagManager.clear(this);
        resetTimer();
    }

    private Timer timer() {
        return ((IAccessorMinecraft) mc).tree$getTimer();
    }

    private void resetTimer() {
        if (timerChanged && isInGame()) timer().timerSpeed = 1;
        timerChanged = false;
        slowing = false;
    }

    @Subscribe
    private final Listener<AttackEvent> onAttack = e -> {
        sinceAttack = 0;
        // jump mode: hop right as you swing so the follow-ups come in on the way down
        if (mode.is("Jump") && mc.thePlayer.onGround && conditions()) jumpNow = true;
    };

    private boolean conditions() {
        if (!lucky) return false;
        if (mousePressed.isEnabled() && !Mouse.isButtonDown(0)) return false;
        if (holdingWeapon.isEnabled() && !InvUtil.holdingWeapon()) return false;
        return !(skipLiquid.isEnabled() && (mc.thePlayer.isInWater() || mc.thePlayer.isInLava()))
                && !mc.thePlayer.isOnLadder() && mc.thePlayer.ridingEntity == null;
    }

    @Subscribe
    private final Listener<TickEvent> onTick = e -> {
        if (!isInGame()) return;
        // chance is rolled in half second windows so it doesn't flicker every tick
        if (window-- <= 0) {
            window = 10;
            lucky = ThreadLocalRandom.current().nextDouble() * 100 < chance.getDouble();
        }
        sinceAttack++;
        boolean fighting = conditions() && sinceAttack < 11;

        if (mode.is("Packet")) {
            packetReady = fighting;
            slowing = false;
            if (hold > 0) LagManager.set(this, 0, hold, false);
            else LagManager.clear(this);
        } else {
            packetReady = false;
            LagManager.clear(this);
            slowing = mode.is("Timer") && fighting && !mc.thePlayer.onGround && mc.thePlayer.motionY < 0
                    && mc.thePlayer.hurtTime != 10 && mc.objectMouseOver != null
                    && mc.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.ENTITY;
        }
    };

    // packet mode: while falling, movement packets get held a little longer each time so we stay "in the air" for the hit
    @Subscribe
    private final Listener<PacketEvent.Send> onSend = e -> {
        if (!(e.getPacket() instanceof C03PacketPlayer)) return;
        C03PacketPlayer c = (C03PacketPlayer) e.getPacket();
        if (!c.isMoving()) return;
        double y = c.getPositionY();
        if (c.isOnGround() || lastY > y) falling = !c.isOnGround();
        lastY = y;
        long max = maxDelay.getInt();
        hold = packetReady && falling ? Math.min(max, hold + max / 5) : 0;
    };

    // timer mode: slow the game while falling onto them, then pay the time back
    @Subscribe
    private final Listener<FrameEvent> onFrame = e -> {
        long now = System.nanoTime();
        double dt = lastFrame == 0 ? 0 : Math.min(0.1, (now - lastFrame) / 1e9);
        lastFrame = now;
        if (!isInGame()) return;
        Timer t = timer();
        if (slowing) {
            t.timerSpeed = timerSpeed.getFloat();
            timerChanged = true;
            debt = Math.min(boost.getDouble() / 50, debt + (1 - timerSpeed.getDouble()) * dt * 20);
            return;
        }
        if (debt > 1) {
            int whole = (int) debt;
            t.elapsedPartialTicks += whole;
            debt -= whole;
        }
        if (timerChanged) {
            t.timerSpeed = 1;
            timerChanged = false;
        }
    };

    @Subscribe
    private final Listener<MoveInputEvent> onInput = e -> {
        if (jumpNow) {
            e.jump = true;
            jumpNow = false;
        }
    };
}
