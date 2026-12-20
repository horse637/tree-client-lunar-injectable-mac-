package me.horse.util;

import me.horse.event.Listener;
import me.horse.event.Subscribe;
import me.horse.event.impl.FrameEvent;
import me.horse.event.impl.PacketEvent;
import me.horse.event.impl.TickEvent;
import me.horse.event.impl.WorldLoadEvent;
import net.minecraft.network.Packet;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.server.S00PacketKeepAlive;
import net.minecraft.network.play.server.S06PacketUpdateHealth;
import net.minecraft.network.play.server.S19PacketEntityStatus;
import net.minecraft.network.play.server.S29PacketSoundEffect;
import net.minecraft.network.play.server.S40PacketDisconnect;
import net.minecraft.util.Vec3;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

// one place that holds packets back. modules ask for a delay, the biggest ask wins
public final class LagManager implements MC {
    public static final LagManager INSTANCE = new LagManager();
    public static final long HOLD = Long.MAX_VALUE;

    private static final Map<Object, long[]> asks = new HashMap<>();
    private static final Deque<Timed> in = new ArrayDeque<>();
    private static final Deque<Timed> out = new ArrayDeque<>();
    private static volatile long inDelay, outDelay;
    private static volatile boolean realtimeDamage;
    private static volatile Vec3 serverPos;

    private LagManager() {
    }

    private static final class Timed {
        final Packet<?> packet;
        final long time = System.currentTimeMillis();

        Timed(Packet<?> packet) {
            this.packet = packet;
        }
    }

    // ms, 0 for none, HOLD to keep everything until cleared
    public static synchronized void set(Object owner, long inbound, long outbound, boolean damageThrough) {
        asks.put(owner, new long[]{inbound, outbound, damageThrough ? 1 : 0});
        recompute();
    }

    public static synchronized void clear(Object owner) {
        if (asks.remove(owner) != null) recompute();
    }

    private static void recompute() {
        long i = 0, o = 0;
        boolean dmg = false;
        for (long[] a : asks.values()) {
            i = Math.max(i, a[0]);
            o = Math.max(o, a[1]);
            dmg |= a[2] == 1;
        }
        inDelay = i;
        outDelay = o;
        realtimeDamage = dmg;
    }

    public static boolean holdingOut() {
        synchronized (out) {
            return !out.isEmpty();
        }
    }

    // where the server last saw us, null when nothing's held
    public static Vec3 serverPos() {
        return holdingOut() ? serverPos : null;
    }

    // lets a module rewrite what's sitting in the outbound queue before it goes
    public static void editOut(java.util.function.Consumer<Packet<?>> edit) {
        synchronized (out) {
            for (Timed t : out) edit.accept(t.packet);
        }
    }

    public static void flushOut() {
        release(out, true, 0);
    }

    public static void flushIn() {
        release(in, true, 0);
    }

    @Subscribe(priority = Subscribe.LOWEST - 1)
    private final Listener<PacketEvent.Receive> onReceive = e -> {
        Packet<?> p = e.getPacket();
        if (p instanceof S40PacketDisconnect) return;
        if (realtimeDamage && (p instanceof S19PacketEntityStatus || p instanceof S06PacketUpdateHealth || p instanceof S29PacketSoundEffect)) return;
        synchronized (in) {
            // once something's queued everything behind it has to wait too, order matters
            if (inDelay == 0 && in.isEmpty() || p instanceof S00PacketKeepAlive && inDelay == 0) return;
            in.add(new Timed(p));
        }
        e.cancel();
    };

    @Subscribe(priority = Subscribe.LOWEST - 1)
    private final Listener<PacketEvent.Send> onSend = e -> {
        Packet<?> p = e.getPacket();
        synchronized (out) {
            if (outDelay == 0 && out.isEmpty()) {
                track(p);
                return;
            }
            out.add(new Timed(p));
        }
        e.cancel();
    };

    private static void track(Packet<?> p) {
        if (p instanceof C03PacketPlayer && ((C03PacketPlayer) p).isMoving()) {
            C03PacketPlayer c = (C03PacketPlayer) p;
            serverPos = new Vec3(c.getPositionX(), c.getPositionY(), c.getPositionZ());
        }
    }

    @SuppressWarnings("unchecked")
    private static void release(Deque<Timed> queue, boolean all, long delay) {
        long cutoff = delay == HOLD ? Long.MIN_VALUE : System.currentTimeMillis() - delay;
        while (true) {
            Timed t;
            synchronized (queue) {
                t = queue.peek();
                if (t == null || !all && t.time > cutoff) return;
                queue.poll();
            }
            if (queue == out) {
                track(t.packet);
                PacketUtil.sendSilent(t.packet);
            } else if (mc.getNetHandler() != null) {
                try {
                    ((Packet<INetHandlerPlayClient>) t.packet).processPacket(mc.getNetHandler());
                } catch (Exception ignored) {
                }
            }
        }
    }

    private void update() {
        if (mc.getNetHandler() == null) {
            reset();
            return;
        }
        release(out, false, outDelay);
        release(in, false, inDelay);
    }

    private static void reset() {
        synchronized (in) {
            in.clear();
        }
        synchronized (out) {
            out.clear();
        }
        serverPos = null;
    }

    @Subscribe(priority = Subscribe.HIGHEST)
    private final Listener<TickEvent> onTick = e -> update();

    @Subscribe
    private final Listener<FrameEvent> onFrame = e -> update();

    @Subscribe
    private final Listener<WorldLoadEvent> onWorld = e -> reset();
}
