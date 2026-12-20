package me.horse.mixin.port;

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
}
