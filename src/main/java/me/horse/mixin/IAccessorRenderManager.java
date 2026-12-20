package me.horse.mixin;

import net.minecraft.client.renderer.entity.RenderManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(RenderManager.class)
public interface IAccessorRenderManager {
    @Accessor("renderPosX")
    double tree$getRenderPosX();

    @Accessor("renderPosY")
    double tree$getRenderPosY();

    @Accessor("renderPosZ")
    double tree$getRenderPosZ();
}
