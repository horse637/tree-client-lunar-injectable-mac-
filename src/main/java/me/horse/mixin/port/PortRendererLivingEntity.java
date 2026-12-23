package me.horse.mixin.port;

import me.horse.port.mc.EntityRenderPatch;
import me.horse.port.mc.PlayerPatch;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = RendererLivingEntity.class, priority = 1010)
public abstract class PortRendererLivingEntity {
    @Inject(method = "renderModel(Lnet/minecraft/entity/EntityLivingBase;FFFFFF)V", at = @At("HEAD"))
    private void tree$fade(EntityLivingBase entity, float a, float b, float c, float d, float e, float scale, CallbackInfo ci) {
        if (PlayerPatch.on()) EntityRenderPatch.fade(entity);
    }

    @Inject(method = "renderModel(Lnet/minecraft/entity/EntityLivingBase;FFFFFF)V", at = @At("RETURN"))
    private void tree$fadeEnd(EntityLivingBase entity, float a, float b, float c, float d, float e, float scale, CallbackInfo ci) {
        EntityRenderPatch.fadeEnd();
    }
}
