package me.horse.module.impl.render;

import me.horse.event.Listener;
import me.horse.event.Subscribe;
import me.horse.event.impl.Render2DEvent;
import me.horse.mixin.IAccessorPlayerControllerMP;
import me.horse.mixin.IAccessorRenderGlobal;
import me.horse.module.Category;
import me.horse.module.Module;
import me.horse.module.ModuleInfo;
import me.horse.setting.BooleanSetting;
import me.horse.setting.ColorSetting;
import me.horse.setting.ModeSetting;
import me.horse.setting.NumberSetting;
import me.horse.ui.Theme;
import me.horse.util.Projection;
import me.horse.util.RenderUtil;
import net.minecraft.client.renderer.DestroyBlockProgress;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.BlockPos;

import java.util.HashMap;
import java.util.Map;

// shows how far along every block being broken near you is, yours and other players'
@ModuleInfo(name = "BreakProgress", description = "Shows block breaking progress", category = Category.RENDER)
public final class BreakProgress extends Module {
    private final ModeSetting mode = register(new ModeSetting("Mode", "Percentage", "Percentage", "Seconds"));
    private final BooleanSetting showManual = register(new BooleanSetting("Show your own", true));
    private final ModeSetting position = register(new ModeSetting("Position", "On block", "On block", "Crosshair"));
    private final ModeSetting colour = register(new ModeSetting("Colour", "White", "White", "Custom", "Gradient", "Theme"));
    private final ColorSetting custom = register(new ColorSetting("Custom colour", 0xFF3FD0E0)).visibleWhen(() -> colour.is("Custom"));
    private final ColorSetting gradientA = register(new ColorSetting("Gradient colour 1", 0xFF3FD0E0)).visibleWhen(() -> colour.is("Gradient"));
    private final ColorSetting gradientB = register(new ColorSetting("Gradient colour 2", 0xFF8C6CFF)).visibleWhen(() -> colour.is("Gradient"));
    private final ModeSetting style = register(new ModeSetting("Style", "Shadow", "Shadow", "Plain"));
    private final NumberSetting size = register(new NumberSetting("Size", 1, 0.5, 2, 0.05).unit("x"));
    private final BooleanSetting bar = register(new BooleanSetting("Progress bar", false));
    private final BooleanSetting fadeIn = register(new BooleanSetting("Fade in", true));
    private final BooleanSetting fadeOut = register(new BooleanSetting("Fade out", false));

    // pos -> {progress 0..1, alpha 0..1, last seen ms}
    private final Map<BlockPos, float[]> shown = new HashMap<>();

    public BreakProgress() {
        group("Main", mode, showManual, position);
        group("Style", colour, custom, gradientA, gradientB, style, size, bar, fadeIn, fadeOut);
    }

    private int color(float t) {
        switch (colour.get()) {
            case "Custom": return custom.get();
            case "Theme": return Theme.accent();
            case "Gradient": {
                int a = gradientA.get(), b = gradientB.get(), r = 0xFF000000;
                for (int sh = 0; sh <= 16; sh += 8) r |= (int) ((a >> sh & 255) + ((b >> sh & 255) - (a >> sh & 255)) * t) << sh;
                return r;
            }
            default: return 0xFFFFFFFF;
        }
    }

    @Subscribe
    private final Listener<Render2DEvent> onRender = e -> {
        if (!isInGame()) return;
        long now = System.currentTimeMillis();
        Map<BlockPos, Float> live = new HashMap<>();
        for (DestroyBlockProgress p : ((IAccessorRenderGlobal) mc.renderGlobal).tree$getDamagedBlocks().values()) {
            if (p.getPosition() == null) continue;
            // ours is handled below with the exact value
            if (p.getPosition().equals(((IAccessorPlayerControllerMP) mc.playerController).tree$getCurrentBlock())) continue;
            live.put(p.getPosition(), (p.getPartialBlockDamage() + 1) / 10f);
        }
        IAccessorPlayerControllerMP pc = (IAccessorPlayerControllerMP) mc.playerController;
        if (showManual.isEnabled() && pc.tree$getIsHittingBlock() && pc.tree$getCurrentBlock() != null) live.put(pc.tree$getCurrentBlock(), pc.tree$getCurBlockDamageMP());

        for (Map.Entry<BlockPos, Float> en : live.entrySet()) {
            float[] s = shown.computeIfAbsent(en.getKey(), k -> new float[]{0, fadeIn.isEnabled() ? 0 : 1, now});
            s[0] = en.getValue();
            s[2] = now;
        }
        shown.entrySet().removeIf(en -> {
            float[] s = en.getValue();
            boolean gone = !live.containsKey(en.getKey());
            if (!gone) s[1] = Math.min(1, s[1] + 0.12f);
            else if (fadeOut.isEnabled()) s[1] -= 0.08f;
            else return true;
            return s[1] <= 0 || now - s[2] > 3000;
        });

        int i = 0;
        for (Map.Entry<BlockPos, float[]> en : shown.entrySet()) {
            BlockPos pos = en.getKey();
            float progress = Math.min(1, en.getValue()[0]), alpha = en.getValue()[1];
            float x, y;
            if (position.is("Crosshair")) {
                x = e.getResolution().getScaledWidth() / 2f;
                y = e.getResolution().getScaledHeight() / 2f + 12 + i++ * 12;
            } else {
                float[] sc = Projection.toScreen(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, e.getResolution());
                if (sc == null) continue;
                x = sc[0];
                y = sc[1];
            }
            String text = mode.is("Percentage") ? Math.round(progress * 100) + "%" : seconds(pos, progress);
            int c = color(progress);
            int a = (int) ((c >>> 24) * Math.max(0, alpha)) << 24 | c & 0xFFFFFF;
            if ((a >>> 24) < 5) continue;
            GlStateManager.pushMatrix();
            GlStateManager.translate(x, y, 0);
            GlStateManager.scale(size.getFloat(), size.getFloat(), 1);
            int w = mc.fontRendererObj.getStringWidth(text);
            GlStateManager.enableBlend();
            mc.fontRendererObj.drawString(text, -w / 2f, -4, a, style.is("Shadow"));
            if (bar.isEnabled()) {
                RenderUtil.fill(-12, 6, 12, 8, (int) (0x80 * alpha) << 24);
                RenderUtil.fill(-12, 6, -12 + 24 * progress, 8, a);
            }
            GlStateManager.popMatrix();
        }
    };

    private String seconds(BlockPos pos, float progress) {
        float perTick = mc.theWorld.getBlockState(pos).getBlock().getPlayerRelativeBlockHardness(mc.thePlayer, mc.theWorld, pos);
        if (perTick <= 0) return "?";
        return String.format("%.1fs", Math.max(0, (1 - progress) / perTick / 20));
    }
}
