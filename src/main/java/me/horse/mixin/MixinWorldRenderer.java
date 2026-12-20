package me.horse.mixin;

import java.nio.IntBuffer;
import me.horse.core.Core;
import me.horse.core.module.modules.Xray;
import net.minecraft.client.renderer.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(WorldRenderer.class)
public abstract class MixinWorldRenderer {
    @Redirect(
        method = "putColorMultiplier",
        at = @At(value = "INVOKE", target = "java/nio/IntBuffer.put(II)Ljava/nio/IntBuffer;", remap = false)
    )
    private IntBuffer redirectPutColorMultiplier(IntBuffer buffer, int index, int color) {
        if (Core.moduleManager == null) {
            return buffer.put(index, color);
        }
        Xray xray = (Xray) Core.moduleManager.modules.get(Xray.class);
        if (xray.isEnabled()) {
            int alpha = (int) ((float) xray.opacity.getValue() * 255.0f / 100.0f) << 24;
            return buffer.put(index, (color & 0xFFFFFF) | alpha);
        }
        return buffer.put(index, color);
    }
}
