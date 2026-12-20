package me.horse.mixin.port;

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
    @Redirect(method = "handleEntityVelocity", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;setVelocity(DDD)V"))
    private void tree$velocity(Entity entity, double x, double y, double z, S12PacketEntityVelocity packet) {
        if (!PlayerPatch.on()) {
            entity.setVelocity(x, y, z);
            return;
        }
        NetHandlerPatch.velocity(entity, packet);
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
