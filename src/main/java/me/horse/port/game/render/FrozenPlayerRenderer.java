package me.horse.port.game.render;

import me.horse.port.module.impl.render.hud.HUDModule;
import java.awt.Color;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;

public final class FrozenPlayerRenderer {
    public String name;
    public Entity entity;
    public float opacity = 0.2F;
    public FrozenPlayerRenderer(String name) { this.name = name; }

    public void render(Entity entity, double x, double y, double z, float yaw, float partialTicks) {
        this.entity = entity;
        GlStateManager.color(1.0F, 1.0F, 0.3F, 0.2F);
        RenderManager manager = Minecraft.getMinecraft().getRenderManager();
        Color color = HUDModule.animatedColor != null ? HUDModule.animatedColor : HUDModule.colorSetting.getColor();
        GlStateManager.color(color.getRed() / 255.0F, color.getGreen() / 255.0F, color.getBlue() / 255.0F, opacity);
        manager.doRenderEntity(entity, x - manager.renderPosX, y - manager.renderPosY, z - manager.renderPosZ, yaw, partialTicks, true);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
    }
}
