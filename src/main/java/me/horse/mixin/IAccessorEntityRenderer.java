package me.horse.mixin;

import net.minecraft.client.renderer.EntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(EntityRenderer.class)
public interface IAccessorEntityRenderer {
    @Invoker("setupCameraTransform")
    void tree$callSetupCameraTransform(float partialTicks, int pass);
}
