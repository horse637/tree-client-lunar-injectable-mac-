package me.horse.mixin;

import me.horse.core.Core;
import me.horse.core.module.modules.Xray;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.BlockModelRenderer;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.resources.model.IBakedModel;
import net.minecraft.util.BlockPos;
import net.minecraft.world.IBlockAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockModelRenderer.class)
public abstract class MixinBlockModelRenderer {
    @Shadow
    public boolean renderModelAmbientOcclusion(
        IBlockAccess blockAccessIn,
        IBakedModel modelIn,
        Block blockIn,
        BlockPos blockPosIn,
        WorldRenderer worldRendererIn,
        boolean checkSides
    ) {
        return false;
    }

    @Inject(
        method = "renderModel(Lnet/minecraft/world/IBlockAccess;Lnet/minecraft/client/resources/model/IBakedModel;Lnet/minecraft/block/state/IBlockState;Lnet/minecraft/util/BlockPos;Lnet/minecraft/client/renderer/WorldRenderer;Z)Z",
        at = @At("HEAD"),
        cancellable = true
    )
    private void onRenderModel(
        IBlockAccess blockAccessIn,
        IBakedModel modelIn,
        IBlockState blockStateIn,
        BlockPos blockPosIn,
        WorldRenderer worldRendererIn,
        boolean checkSides,
        CallbackInfoReturnable<Boolean> cir
    ) {
        if (Core.moduleManager == null) {
            return;
        }
        if (Core.moduleManager.modules.get(Xray.class).isEnabled()) {
            cir.setReturnValue(
                this.renderModelAmbientOcclusion(blockAccessIn, modelIn, blockStateIn.getBlock(), blockPosIn, worldRendererIn, checkSides)
            );
        }
    }
}
