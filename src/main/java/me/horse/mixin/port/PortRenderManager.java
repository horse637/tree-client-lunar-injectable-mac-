package me.horse.mixin.port;

import me.horse.port.mc.EntityRenderPatch;
import me.horse.port.mc.PlayerPatch;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = RenderManager.class, priority = 1010)
public abstract class PortRenderManager {
    @Inject(method = "renderEntityStatic", at = @At("HEAD"))
    private void tree$pre(Entity entity, float partialTicks, boolean hideBox, CallbackInfoReturnable<Boolean> cir) {
        if (PlayerPatch.on()) EntityRenderPatch.pre(entity);
    }

    @Inject(method = "renderEntityStatic", at = @At("RETURN"))
    private void tree$post(Entity entity, float partialTicks, boolean hideBox, CallbackInfoReturnable<Boolean> cir) {
        EntityRenderPatch.post(entity);
    }
}
