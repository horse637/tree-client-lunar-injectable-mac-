package me.horse.mixin;

import me.horse.core.Core;
import me.horse.core.module.modules.Chams;
import me.horse.core.module.modules.ESP;
import me.horse.core.module.modules.NameTags;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.entity.EntityLivingBase;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = RendererLivingEntity.class, priority = 991)
public abstract class MixinRendererLivingEntity<T extends EntityLivingBase> extends Render<T> {
    @Unique
    private boolean chamsPolygonOffsetActive = false;

    protected MixinRendererLivingEntity(RenderManager renderManager) {
        super(renderManager);
    }

    @Inject(method = "doRender(Lnet/minecraft/entity/EntityLivingBase;DDDFF)V", at = @At("HEAD"))
    private void onPreDoRender(T entity, double x, double y, double z, float entityYaw, float partialTicks, CallbackInfo ci) {
        if (Core.moduleManager == null) {
            return;
        }
        Chams chams = (Chams) Core.moduleManager.modules.get(Chams.class);
        if (chams.isEnabled() && chams.shouldRenderChams(entity)) {
            GL11.glEnable(32823);
            GL11.glPolygonOffset(1.0f, -2500000.0f);
            this.chamsPolygonOffsetActive = true;
        }
    }

    @Inject(method = "doRender(Lnet/minecraft/entity/EntityLivingBase;DDDFF)V", at = @At("RETURN"))
    private void onPostDoRender(T entity, double x, double y, double z, float entityYaw, float partialTicks, CallbackInfo ci) {
        if (this.chamsPolygonOffsetActive) {
            GL11.glPolygonOffset(1.0f, 2500000.0f);
            GL11.glDisable(32823);
            this.chamsPolygonOffsetActive = false;
        }
    }

    @Inject(method = "canRenderName(Lnet/minecraft/entity/EntityLivingBase;)Z", at = @At("HEAD"), cancellable = true)
    private void onCanRenderName(T entity, CallbackInfoReturnable<Boolean> cir) {
        if (Core.moduleManager == null) {
            return;
        }
        NameTags nameTags = (NameTags) Core.moduleManager.modules.get(NameTags.class);
        if (nameTags.isEnabled() && nameTags.shouldRenderTags(entity)) {
            cir.setReturnValue(false);
            return;
        }
        ESP esp = (ESP) Core.moduleManager.modules.get(ESP.class);
        if (esp.isEnabled() && !esp.shouldRenderTags()) {
            cir.setReturnValue(false);
        }
    }
}
