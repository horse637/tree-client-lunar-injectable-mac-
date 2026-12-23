package me.horse.port.mc;

import net.minecraft.util.Vec3;
import net.minecraft.network.play.client.C17PacketCustomPayload;
import net.minecraft.network.PacketBuffer;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerAddress;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.ClientBrandRetriever;
import me.horse.port.util.sunshine.SunshineAnticheat;
import me.horse.port.util.anticheat.entity.TrackedFakePlayer;
import me.horse.port.event.ServerConnectionAttemptEvent;
import me.horse.port.event.ClientBrandEvent;
import java.net.InetSocketAddress;
import java.net.InetAddress;
import io.netty.buffer.Unpooled;
import me.horse.port.Engine;
import me.horse.port.event.EventBus;
import me.horse.port.event.IncomingVelocityEvent;
import me.horse.port.event.TeleportEvent;
import me.horse.port.module.impl.combat.KnockbackDelayModule;
import me.horse.port.module.impl.movement.longjump.FireballLongJumpTechnique;
import me.horse.port.server.ServerType;
import me.horse.port.util.anticheat.ServerTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.network.play.server.S27PacketExplosion;
import net.minecraft.world.Explosion;

public final class NetHandlerPatch {
    private NetHandlerPatch() {}

    private static String host;
    private static int port;
    private static ServerData server;

    public static void connecting(String ip, int serverPort) {
        host = ip;
        port = serverPort;
        server = Minecraft.getMinecraft().getCurrentServerData();
        if (ServerTracker.INSTANCE != null) {
            ServerTracker.INSTANCE.field24 = ip;
            ServerTracker.INSTANCE.field28 = server;
        }
    }

    // on the connector thread, right before the socket opens
    public static void connect(InetAddress address) {
        if (host == null) return;
        EventBus.post(new ServerConnectionAttemptEvent(host, address, server, port));
        disconnect();
        Mc.sunshine = new SunshineAnticheat();
    }

    public static void local() {
        host = null;
        EventBus.post(new ServerConnectionAttemptEvent("localhost"));
        Mc.sunshine = new SunshineAnticheat();
    }

    public static void login(NetworkManager net) {
        if (ServerTracker.INSTANCE == null || ServerTracker.INSTANCE.serverState == null) return;
        ServerTracker.INSTANCE.serverState.field32 = net;
        if (ServerTracker.INSTANCE.serverState.field36 != null) ServerTracker.INSTANCE.serverState.field36.reset();
    }

    // something else opened the connection for us, set up the tracker from what we know
    public static void ensureServer(NetworkManager net) {
        if (Mc.sunshine == null) Mc.sunshine = new SunshineAnticheat();
        if (ServerTracker.INSTANCE == null || ServerTracker.INSTANCE.serverState != null) return;
        ServerData data = Minecraft.getMinecraft().getCurrentServerData();
        if (Minecraft.getMinecraft().isSingleplayer() || data == null) {
            EventBus.post(new ServerConnectionAttemptEvent("localhost"));
        } else {
            ServerAddress address = ServerAddress.fromString(data.serverIP);
            InetAddress ip = net.getRemoteAddress() instanceof InetSocketAddress socket ? socket.getAddress() : null;
            EventBus.post(new ServerConnectionAttemptEvent(address.getIP(), ip, data, address.getPort()));
        }
        login(net);
    }

    public static void brand(NetworkManager net, Packet<?> packet) {
        ClientBrandEvent event = new ClientBrandEvent(ClientBrandRetriever.getClientModName());
        String brand = event.brand;
        EventBus.post(event);
        // keep the packet as it was unless a module wants another brand
        if (!event.isCancelled()) {
            net.sendPacket(event.brand.equals(brand) ? packet
                    : new C17PacketCustomPayload("MC|Brand", new PacketBuffer(Unpooled.buffer()).writeString(event.brand)));
        }
        for (C17PacketCustomPayload extra : event.packets) net.sendPacket(extra);
    }

    public static void trackedMove(Entity entity) {
        if (!(entity instanceof EntityPlayer) || entity instanceof EntityPlayerSP) return;
        if (ServerTracker.INSTANCE == null || ServerTracker.INSTANCE.entityTracker == null) return;
        if (ServerTracker.INSTANCE.entityTracker.get(entity) instanceof TrackedFakePlayer fake && fake.fakePreview != null) {
            fake.fakePreview.field12 = new Vec3(entity.posX, entity.posY, entity.posZ);
        }
    }

    public static boolean velocityAllowed(S12PacketEntityVelocity packet) {
        IncomingVelocityEvent event = EventBus.post(new IncomingVelocityEvent(packet, false));
        KnockbackDelayModule kd = KnockbackDelayModule.INSTANCE;
        if (!event.isCancelled() && kd != null && kd.isEnabled() && Minecraft.getMinecraft().thePlayer != null) {
            synchronized (kd.lock) {
                if (event.hasVelocity() && !event.suppressApplication && kd.isDamageValid()) kd.damageConsumed = true;
            }
        }
        return !event.suppressApplication && !event.isCancelled();
    }

    public static void fireball(Entity entity) {
        if (!(entity instanceof EntityFireball fireball) || ServerTracker.INSTANCE.serverState == null
                || ServerTracker.INSTANCE.serverState.antiCheatModel == null
                || ServerTracker.INSTANCE.serverState.antiCheatModel.serverType != ServerType.HYPIXEL) return;
        double speed = Math.sqrt(entity.motionX * entity.motionX + entity.motionY * entity.motionY + entity.motionZ * entity.motionZ);
        if (speed > 1.0E-4D) {
            fireball.accelerationX = entity.motionX / speed * 0.1D;
            fireball.accelerationY = entity.motionY / speed * 0.1D;
            fireball.accelerationZ = entity.motionZ / speed * 0.1D;
        }
    }

    public static void explosion(S27PacketExplosion packet) {
        Minecraft mc = Minecraft.getMinecraft();
        boolean suppress = FireballLongJumpTechnique.INSTANCE != null && FireballLongJumpTechnique.INSTANCE.isHidingWaitingExplosion();
        IncomingVelocityEvent event = new IncomingVelocityEvent(packet, suppress);
        KnockbackDelayModule kd = KnockbackDelayModule.INSTANCE;
        if (kd != null && kd.isEnabled() && mc.thePlayer != null) {
            synchronized (kd.lock) {
                kd.damageConsumed = true;
            }
        }
        EventBus.post(event);
        if (event.isCancelled()) return;
        if (!event.suppressApplication) {
            Explosion explosion = new Explosion(mc.theWorld, null, packet.getX(), packet.getY(), packet.getZ(), packet.getStrength(), packet.getAffectedBlockPositions());
            explosion.doExplosionB(true);
        }
        if (!packet.tree$suppressPlayerMotion) {
            mc.thePlayer.motionX += packet.func_149149_c();
            mc.thePlayer.motionY += packet.func_149144_d();
            mc.thePlayer.motionZ += packet.func_149147_e();
        }
    }

    public static TeleportEvent lastTeleport;

    public static void teleport(EntityPlayer player, NetworkManager net, S08PacketPlayerPosLook packet, double x, double y, double z, float yaw, float pitch) {
        TeleportEvent pre = EventBus.post(new TeleportEvent(x, y, z, yaw, pitch, packet.func_179834_f(), true));
        player.setPositionAndRotation(pre.x, pre.y, pre.z, pre.yaw, pre.pitch);
        for (Packet<?> ack : pre.acknowledgements) net.sendPacket(ack);
        lastTeleport = pre;
    }

    public static void teleportPost() {
        TeleportEvent pre = lastTeleport;
        if (pre == null) return;
        lastTeleport = null;
        TeleportEvent post = new TeleportEvent(pre.x, pre.y, pre.z, pre.yaw, pre.pitch, pre.relativeFlags, false);
        post.acknowledgements = new java.util.ArrayList<>(pre.acknowledgements);
        EventBus.post(post);
    }

    public static void disconnect() {
        if (Engine.outboundPacketQueue != null) Engine.outboundPacketQueue.clear();
        if (Engine.inboundPacketQueue != null) Engine.inboundPacketQueue.clear();
    }
}
