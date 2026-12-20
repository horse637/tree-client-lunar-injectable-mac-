package me.horse.port.mc;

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

    public static void velocity(Entity entity, S12PacketEntityVelocity packet) {
        IncomingVelocityEvent event = EventBus.post(new IncomingVelocityEvent(packet, false));
        KnockbackDelayModule kd = KnockbackDelayModule.INSTANCE;
        if (!event.isCancelled() && kd != null && kd.isEnabled() && Minecraft.getMinecraft().thePlayer != null) {
            synchronized (kd.lock) {
                if (event.hasVelocity() && !event.suppressApplication && kd.isDamageValid()) kd.damageConsumed = true;
            }
        }
        if (event.suppressApplication || event.isCancelled()) return;
        entity.setVelocity(packet.getMotionX() / 8000.0D, packet.getMotionY() / 8000.0D, packet.getMotionZ() / 8000.0D);
        if (entity instanceof EntityFireball && ServerTracker.INSTANCE.serverState != null
                && ServerTracker.INSTANCE.serverState.antiCheatModel != null
                && ServerTracker.INSTANCE.serverState.antiCheatModel.serverType == ServerType.HYPIXEL) {
            EntityFireball fireball = (EntityFireball) entity;
            double d0 = Math.sqrt(entity.motionX * entity.motionX + entity.motionY * entity.motionY + entity.motionZ * entity.motionZ);
            if (d0 > 1.0E-4D) {
                fireball.accelerationX = entity.motionX / d0 * 0.1D;
                fireball.accelerationY = entity.motionY / d0 * 0.1D;
                fireball.accelerationZ = entity.motionZ / d0 * 0.1D;
            }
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
