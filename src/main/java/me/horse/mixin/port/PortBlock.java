package me.horse.mixin.port;

import java.util.List;
import me.horse.port.event.BlockCollisionCandidateEvent;
import me.horse.port.event.EventBus;
import me.horse.port.mc.Mc;
import me.horse.port.mc.PlayerPatch;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Block.class, priority = 1010)
public abstract class PortBlock {
    @Inject(method = "addCollisionBoxesToList", at = @At("HEAD"), cancellable = true)
    private void tree$collision(World world, BlockPos pos, IBlockState state, AxisAlignedBB mask, List<AxisAlignedBB> list, Entity entity, CallbackInfo ci) {
        if (!PlayerPatch.on() || !Mc.collisionEvents || entity == null || !Mc.isUser(entity)) return;
        Block self = (Block) (Object) this;
        AxisAlignedBB box = self.getCollisionBoundingBox(world, pos, state);
        BlockCollisionCandidateEvent event = EventBus.post(new BlockCollisionCandidateEvent(self, pos, box, list, Mc.collisionContext));
        ci.cancel();
        if (event.isCancelled()) return;
        if (event.boundingBox != null && mask.intersectsWith(event.boundingBox)) list.add(event.boundingBox);
    }
}
