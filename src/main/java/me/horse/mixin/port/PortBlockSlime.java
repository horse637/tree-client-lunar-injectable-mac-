package me.horse.mixin.port;

import me.horse.port.event.EventBus;
import me.horse.port.event.SlimeBounceEvent;
import me.horse.port.event.SlimeSlowdownEvent;
import me.horse.port.mc.Mc;
import me.horse.port.mc.PlayerPatch;
import net.minecraft.block.Block;
import net.minecraft.block.BlockSlime;
import net.minecraft.entity.Entity;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BlockSlime.class, priority = 1010)
public abstract class PortBlockSlime {
    @Inject(method = "onLanded", at = @At("HEAD"), cancellable = true)
    private void tree$bounce(World world, Entity entity, CallbackInfo ci) {
        if (!PlayerPatch.on() || !Mc.isUser(entity) || entity.isSneaking() || entity.motionY >= 0.0D) return;
        if (!EventBus.post(new SlimeBounceEvent(true)).bounceAllowed) ci.cancel();
    }

    @Inject(method = "onEntityCollidedWithBlock(Lnet/minecraft/world/World;Lnet/minecraft/util/BlockPos;Lnet/minecraft/entity/Entity;)V", at = @At("HEAD"), cancellable = true)
    private void tree$slow(World world, BlockPos pos, Entity entity, CallbackInfo ci) {
        if (!PlayerPatch.on() || !Mc.isUser(entity) || Math.abs(entity.motionY) >= 0.1D || entity.isSneaking()) return;
        ci.cancel();
        SlimeSlowdownEvent event = EventBus.post(new SlimeSlowdownEvent(0.8F, 0.4D + Math.abs(entity.motionY) * 0.2D));
        ((Block) (Object) this).slipperiness = event.slipperiness;
        entity.motionX *= event.horizontalDamping;
        entity.motionZ *= event.horizontalDamping;
    }
}
