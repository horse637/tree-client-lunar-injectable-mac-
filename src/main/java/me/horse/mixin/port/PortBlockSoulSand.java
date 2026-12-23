package me.horse.mixin.port;

import me.horse.port.mc.Mc;
import me.horse.port.mc.PlayerPatch;
import me.horse.port.module.impl.movement.TerrainMode;
import me.horse.port.module.impl.movement.TerrainModule;
import net.minecraft.block.BlockSoulSand;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BlockSoulSand.class, priority = 1010)
public abstract class PortBlockSoulSand {
    @Inject(method = "onEntityCollidedWithBlock(Lnet/minecraft/world/World;Lnet/minecraft/util/BlockPos;Lnet/minecraft/block/state/IBlockState;Lnet/minecraft/entity/Entity;)V", at = @At("HEAD"), cancellable = true)
    private void tree$slow(World world, BlockPos pos, IBlockState state, Entity entity, CallbackInfo ci) {
        TerrainModule terrain = TerrainModule.INSTANCE;
        if (!PlayerPatch.on() || !Mc.isUser(entity) || terrain == null || !terrain.isActive() || !terrain.soulSand.isEnabled()) return;
        TerrainMode mode = terrain.mode.getValue();
        if (mode == TerrainMode.VANILLA || mode == TerrainMode.VULCAN) ci.cancel();
    }
}
