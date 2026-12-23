package me.horse.mixin.port;

import net.minecraft.network.play.server.S18PacketEntityTeleport;
import net.minecraft.network.play.server.S14PacketEntity;
import me.horse.port.util.HousingRedWoolLimiter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import me.horse.port.event.DisconnectTeardownEvent;
import me.horse.port.event.EventBus;
import me.horse.port.event.PacketAppliedEvent;
import me.horse.port.event.ScreenEventPhase;
import me.horse.port.event.ServerJoinCompleteEvent;
import me.horse.port.mc.NetHandlerPatch;
import me.horse.port.mc.PlayerPatch;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.network.play.server.S27PacketExplosion;
import net.minecraft.util.IChatComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = NetHandlerPlayClient.class, priority = 1010)
public abstract class PortNetHandlerPlayClient {
    // the event comes before the entity lookup so it also fires for entities we don't know
    @Redirect(method = "handleEntityVelocity", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/WorldClient;getEntityByID(I)Lnet/minecraft/entity/Entity;"))
    private Entity tree$velocityEntity(WorldClient world, int id, S12PacketEntityVelocity packet) {
        return PlayerPatch.on() && !NetHandlerPatch.velocityAllowed(packet) ? null : world.getEntityByID(id);
    }

    @Redirect(method = "handleEntityVelocity", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;setVelocity(DDD)V"))
    private void tree$velocity(Entity entity, double x, double y, double z) {
        entity.setVelocity(x, y, z);
        if (PlayerPatch.on()) NetHandlerPatch.fireball(entity);
    }

    @Inject(method = "handleExplosion", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/PacketThreadUtil;checkThreadAndEnqueue(Lnet/minecraft/network/Packet;Lnet/minecraft/network/INetHandler;Lnet/minecraft/util/IThreadListener;)V", shift = At.Shift.AFTER), cancellable = true)
    private void tree$explosion(S27PacketExplosion packet, CallbackInfo ci) {
        if (!PlayerPatch.on()) return;
        ci.cancel();
        NetHandlerPatch.explosion(packet);
    }

    @Redirect(method = "handlePlayerPosLook", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/EntityPlayer;setPositionAndRotation(DDDFF)V"))
    private void tree$teleport(EntityPlayer player, double x, double y, double z, float yaw, float pitch, S08PacketPlayerPosLook packet) {
        if (!PlayerPatch.on()) {
            player.setPositionAndRotation(x, y, z, yaw, pitch);
            return;
        }
        NetHandlerPatch.teleport(player, ((NetHandlerPlayClient) (Object) this).netManager, packet, x, y, z, yaw, pitch);
    }

    // the engine already sent its own acknowledgements
    @Redirect(method = "handlePlayerPosLook", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/NetworkManager;sendPacket(Lnet/minecraft/network/Packet;)V"))
    private void tree$teleportAck(NetworkManager net, Packet<?> packet) {
        if (NetHandlerPatch.lastTeleport == null) net.sendPacket(packet);
    }

    @Inject(method = "handlePlayerPosLook", at = @At("RETURN"))
    private void tree$teleportPost(S08PacketPlayerPosLook packet, CallbackInfo ci) {
        NetHandlerPatch.teleportPost();
    }

    @Inject(method = "handleJoinGame", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/PacketThreadUtil;checkThreadAndEnqueue(Lnet/minecraft/network/Packet;Lnet/minecraft/network/INetHandler;Lnet/minecraft/util/IThreadListener;)V", shift = At.Shift.AFTER))
    private void tree$joining(net.minecraft.network.play.server.S01PacketJoinGame packet, CallbackInfo ci) {
        if (PlayerPatch.on()) NetHandlerPatch.ensureServer(((NetHandlerPlayClient) (Object) this).netManager);
    }

    @Redirect(method = "handleJoinGame", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/NetworkManager;sendPacket(Lnet/minecraft/network/Packet;)V"))
    private void tree$brand(NetworkManager net, Packet<?> packet) {
        if (PlayerPatch.on()) NetHandlerPatch.brand(net, packet);
        else net.sendPacket(packet);
    }

    @Inject(method = "handleEntityMovement", at = @At("RETURN"))
    private void tree$entityMoved(S14PacketEntity packet, CallbackInfo ci) {
        if (PlayerPatch.on()) NetHandlerPatch.trackedMove(packet.getEntity(((NetHandlerPlayClient) (Object) this).clientWorldController));
    }

    @Inject(method = "handleEntityTeleport", at = @At("RETURN"))
    private void tree$entityTeleported(S18PacketEntityTeleport packet, CallbackInfo ci) {
        if (PlayerPatch.on()) NetHandlerPatch.trackedMove(((NetHandlerPlayClient) (Object) this).clientWorldController.getEntityByID(packet.getEntityId()));
    }

    @Inject(method = "handleBlockChange", at = @At("HEAD"), cancellable = true)
    private void tree$blockFlood(net.minecraft.network.play.server.S23PacketBlockChange packet, CallbackInfo ci) {
        if (PlayerPatch.on() && !Minecraft.getMinecraft().isCallingFromMinecraftThread() && !HousingRedWoolLimiter.allowBlockChange(packet)) ci.cancel();
    }

    @Inject(method = "handleJoinGame", at = @At("RETURN"))
    private void tree$joined(net.minecraft.network.play.server.S01PacketJoinGame packet, CallbackInfo ci) {
        if (!PlayerPatch.on()) return;
        EventBus.post(new PacketAppliedEvent(packet));
        EventBus.post(new ServerJoinCompleteEvent());
    }

    @Inject(method = "handleSpawnObject", at = @At("RETURN"))
    private void tree$handleSpawnObject(net.minecraft.network.play.server.S0EPacketSpawnObject packet, CallbackInfo ci) {
        tree$applied(packet);
    }

    @Inject(method = "handleEntityMetadata", at = @At("RETURN"))
    private void tree$handleEntityMetadata(net.minecraft.network.play.server.S1CPacketEntityMetadata packet, CallbackInfo ci) {
        tree$applied(packet);
    }

    @Inject(method = "handleBlockChange", at = @At("RETURN"))
    private void tree$handleBlockChange(net.minecraft.network.play.server.S23PacketBlockChange packet, CallbackInfo ci) {
        tree$applied(packet);
    }

    @Inject(method = "handleChat", at = @At("RETURN"))
    private void tree$handleChat(net.minecraft.network.play.server.S02PacketChat packet, CallbackInfo ci) {
        tree$applied(packet);
    }

    @Inject(method = "handleSpawnMob", at = @At("RETURN"))
    private void tree$handleSpawnMob(net.minecraft.network.play.server.S0FPacketSpawnMob packet, CallbackInfo ci) {
        tree$applied(packet);
    }

    @Inject(method = "handleSetSlot", at = @At("RETURN"))
    private void tree$handleSetSlot(net.minecraft.network.play.server.S2FPacketSetSlot packet, CallbackInfo ci) {
        tree$applied(packet);
    }

    @Inject(method = "handleWindowItems", at = @At("RETURN"))
    private void tree$handleWindowItems(net.minecraft.network.play.server.S30PacketWindowItems packet, CallbackInfo ci) {
        tree$applied(packet);
    }

    @Inject(method = "handleEntityEquipment", at = @At("RETURN"))
    private void tree$handleEntityEquipment(net.minecraft.network.play.server.S04PacketEntityEquipment packet, CallbackInfo ci) {
        tree$applied(packet);
    }

    @Inject(method = "handlePlayerListItem", at = @At("RETURN"))
    private void tree$handlePlayerListItem(net.minecraft.network.play.server.S38PacketPlayerListItem packet, CallbackInfo ci) {
        tree$applied(packet);
    }

    @Inject(method = "handleCustomPayload", at = @At("RETURN"))
    private void tree$handleCustomPayload(net.minecraft.network.play.server.S3FPacketCustomPayload packet, CallbackInfo ci) {
        tree$applied(packet);
    }

    @Inject(method = "handleTeams", at = @At("RETURN"))
    private void tree$handleTeams(net.minecraft.network.play.server.S3EPacketTeams packet, CallbackInfo ci) {
        tree$applied(packet);
    }

    private void tree$applied(Packet<?> packet) {
        if (PlayerPatch.on()) EventBus.post(new PacketAppliedEvent(packet));
    }

    @Inject(method = "onDisconnect", at = @At("HEAD"))
    private void tree$disconnect(IChatComponent reason, CallbackInfo ci) {
        if (PlayerPatch.on()) NetHandlerPatch.disconnect();
    }

    @Inject(method = "onDisconnect", at = @At("RETURN"))
    private void tree$disconnected(IChatComponent reason, CallbackInfo ci) {
        if (PlayerPatch.on()) EventBus.post(new DisconnectTeardownEvent(ScreenEventPhase.SERVER, reason));
    }
}
