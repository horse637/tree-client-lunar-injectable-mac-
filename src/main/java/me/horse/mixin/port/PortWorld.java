package me.horse.mixin.port;

import me.horse.port.event.EntityPreUpdateEvent;
import me.horse.port.util.SimulationPlayer;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.List;
import me.horse.port.event.CollisionBoxesEvent;
import me.horse.port.event.EventBus;
import me.horse.port.mc.Mc;
import me.horse.port.mc.PlayerPatch;
import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = World.class, priority = 1010)
public abstract class PortWorld {
    @Inject(method = "getCollidingBoundingBoxes", at = @At("RETURN"))
    private void tree$boxes(Entity entity, AxisAlignedBB bb, CallbackInfoReturnable<List<AxisAlignedBB>> cir) {
        if (PlayerPatch.on() && Mc.collisionEvents && entity != null && Mc.isUser(entity)) {
            EventBus.post(new CollisionBoxesEvent(cir.getReturnValue()));
        }
    }

    @Inject(method = "getCollidingBoundingBoxes", at = @At("RETURN"))
    private void tree$simulatedBox(Entity entity, AxisAlignedBB bb, CallbackInfoReturnable<List<AxisAlignedBB>> cir) {
        if (!(entity instanceof SimulationPlayer)) return;
        AxisAlignedBB extra = ((SimulationPlayer) entity).field692;
        if (extra != null && extra.intersectsWith(bb)) cir.getReturnValue().add(extra);
    }

    @Inject(method = "updateEntity", at = @At("HEAD"))
    private void tree$entityUpdate(Entity entity, CallbackInfo ci) {
        if (PlayerPatch.on()) EventBus.post(new EntityPreUpdateEvent(entity));
    }
}
