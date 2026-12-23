package me.horse.mixin.port;

import me.horse.port.event.BlockRenderStateEvent;
import me.horse.port.mc.PlayerPatch;
import me.horse.port.util.anticheat.ServerTracker;
import net.minecraft.block.BlockBed;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.BlockRendererDispatcher;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.IBlockAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = BlockRendererDispatcher.class, priority = 1010)
public abstract class PortBlockRendererDispatcher {
    @Inject(method = "renderBlock", at = @At("HEAD"))
    private void tree$bed(IBlockState state, BlockPos pos, IBlockAccess world, WorldRenderer renderer, CallbackInfoReturnable<Boolean> cir) {
        if (!PlayerPatch.on() || ServerTracker.INSTANCE == null || state.getBlock() != Blocks.bed) return;
        if (state.getValue(BlockBed.PART) == BlockBed.EnumPartType.HEAD) ServerTracker.INSTANCE.onBedRemoved(new BlockRenderStateEvent(pos, state));
    }
}
