package me.horse.mixin;

import net.minecraft.client.renderer.DestroyBlockProgress;
import net.minecraft.client.renderer.RenderGlobal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

@Mixin(RenderGlobal.class)
public interface IAccessorRenderGlobal {
    @Accessor("damagedBlocks")
    Map<Integer, DestroyBlockProgress> tree$getDamagedBlocks();
}
