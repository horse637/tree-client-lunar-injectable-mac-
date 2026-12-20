package me.horse.mixin;

import me.horse.core.Core;
import me.horse.core.module.modules.AntiObbyTrap;
import me.horse.core.module.modules.Jesus;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(World.class)
public abstract class MixinWorld {
    @Redirect(
        method = "handleMaterialAcceleration",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;isPushedByWater()Z")
    )
    private boolean redirectIsPushedByWater(Entity entity) {
        if (entity instanceof EntityPlayerSP && Core.moduleManager != null) {
            Jesus jesus = (Jesus) Core.moduleManager.modules.get(Jesus.class);
            if (jesus.isEnabled() && jesus.noPush.getValue()) {
                return false;
            }
        }
        return entity.isPushedByWater();
    }

    @Redirect(
        method = "rayTraceBlocks(Lnet/minecraft/util/Vec3;Lnet/minecraft/util/Vec3;ZZZ)Lnet/minecraft/util/MovingObjectPosition;",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getBlockState(Lnet/minecraft/util/BlockPos;)Lnet/minecraft/block/state/IBlockState;")
    )
    private IBlockState redirectRayTraceBlockState(World world, BlockPos pos) {
        if (Core.moduleManager == null) {
            return world.getBlockState(pos);
        }
        AntiObbyTrap antiObbyTrap = (AntiObbyTrap) Core.moduleManager.modules.get(AntiObbyTrap.class);
        if (antiObbyTrap.isEnabled() && antiObbyTrap.isTrappedBlock(world, pos)) {
            if (antiObbyTrap.setAir.getValue()) {
                world.setBlockToAir(pos);
            }
            return Blocks.air.getDefaultState();
        }
        return world.getBlockState(pos);
    }
}
